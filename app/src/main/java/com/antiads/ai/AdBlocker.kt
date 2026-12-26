package com.antiads.ai

import java.util.Locale

object AdBlocker {

    private val blockedDomains = setOf(

        // GOOGLE ADS
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",

        // PUBLICIDAD DE VIDEO
        "aniview.com",
        "imasdk.googleapis.com",
        "spotx.tv",
        "freewheel.tv",
        "springserve.com",
        "advertising.com",

        // REDES PUBLICITARIAS
        "adnxs.com",
        "adsrvr.org",
        "adform.net",
        "adcolony.com",
        "applovin.com",
        "vungle.com",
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
        "mgid.com",
        "inmobi.com",
        "indexexchange.com",
        "sharethrough.com",
        "yieldmo.com",

        // PUBLICIDAD Y RASTREADORES
        "taboola.com",
        "outbrain.com",
        "scorecardresearch.com",
        "moatads.com",
        "popads.net",
        "propellerads.com",
        "quantserve.com",
        "demdex.net",
        "exelator.com",
        "bluekai.com",
        "rlcdn.com",
        "eyeota.net",
        "serving-sys.com",
        "adroll.com",

        // PUBLICIDAD DE APUESTAS
        "ads.1xbet.com",
        "ads.1xbet.net",
        "tracking.1xbet.com",
        "banners.1xbet.com",
        "advert.1xbet.com",

        // OTRAS REDES
        "popcash.net",
        "popunder.net",
        "onclickads.net",
        "adcash.com",
        "hilltopads.net",
        "trafficjunky.net",
        "juicyads.com",
        "exoclick.com",
        "adsterra.com",

        // NUEVOS DOMINIOS IDENTIFICADOS
        "1osb.com",
        "eng45.com",
        "veuveatar.cyou",
        "herbertacheer.qpon",
        "powdrycycas.qpon"
    )

    fun shouldBlock(domain: String): Boolean {

        val host = domain
            .trim()
            .trimEnd('.')
            .lowercase(Locale.ROOT)

        if (host.isEmpty()) return false

        return blockedDomains.any { blocked ->
            host == blocked ||
            host.endsWith(".$blocked")
        }
    }
}
