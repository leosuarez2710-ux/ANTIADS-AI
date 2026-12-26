
package com.antiads.ai

import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Bundle
import android.os.Message
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import java.net.URLEncoder

private val Background = Color(0xFF080D18)
private val Panel = Color(0xFF111C2E)
private val Blue = Color(0xFF16B9FF)
private val Green = Color(0xFF20D995)

private const val BANNER_BLOCKER = """
(function() {
    if (window.__antiAdsBannerStarted) return;
    window.__antiAdsBannerStarted = true;

    const blockedDomains = [
        'flaxyr',
        'doubleclick.net',
        'googlesyndication.com',
        'googleadservices.com',
        'adnxs.com',
        'popads.net',
        'propellerads.com',
        'exoclick.com'
    ];

    const selectors = [
        'iframe',
        '[id*="banner" i]',
        '[class*="banner" i]',
        '[id*="advert" i]',
        '[class*="advert" i]',
        '[id*="ad-container" i]',
        '[class*="ad-container" i]',
        '[class*="sponsor" i]',
        '[id*="popup" i]',
        '[class*="popup" i]'
    ];

    function removeBanners() {
        document.querySelectorAll(selectors.join(',')).forEach(function(el) {
            if (!el || !el.isConnected) return;

            const info = (
                (el.id || '') + ' ' +
                (typeof el.className === 'string' ? el.className : '') + ' ' +
                (el.getAttribute('src') || '') + ' ' +
                (el.getAttribute('href') || '')
            ).toLowerCase();

            const domainMatch = blockedDomains.some(function(domain) {
                return info.includes(domain);
            });

            const rect = el.getBoundingClientRect();
            const style = window.getComputedStyle(el);

            const bannerLike =
                rect.width > 100 &&
                rect.height > 0 &&
                rect.height < 350 &&
                (
                    style.position === 'fixed' ||
                    style.position === 'absolute' ||
                    info.includes('banner') ||
                    info.includes('advert') ||
                    info.includes('popup')
                );

            if (domainMatch || bannerLike) {
                el.style.setProperty('display', 'none', 'important');
                el.style.setProperty('visibility', 'hidden', 'important');
                el.style.setProperty('pointer-events', 'none', 'important');
            }
        });
    }

    function startObserver() {
        if (!document.documentElement) return;

        removeBanners();

        const observer = new MutationObserver(function() {
            removeBanners();
        });

        observer.observe(document.documentElement, {
            childList: true,
            subtree: true,
            attributes: true,
            attributeFilter: ['class', 'id', 'src', 'style']
        });

        setInterval(removeBanners, 2000);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', startObserver);
    } else {
        startObserver();
    }
})();
"""

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AntiAdsScreen()
        }
    }
}

@Composable
fun AntiAdsScreen() {

    val context = LocalContext.current

    var protection by remember { mutableStateOf(false) }
    var showBrowser by remember { mutableStateOf(false) }

    var blockedCount by remember {
        mutableLongStateOf(AdBlockStats.getBlockedCount())
    }

    LaunchedEffect(Unit) {
        while (true) {
            blockedCount = AdBlockStats.getBlockedCount()
            delay(1000)
        }
    }

    val vpnPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == android.app.Activity.RESULT_OK) {

                val intent = Intent(
                    context,
                    AdBlockVpnService::class.java
                ).apply {
                    action = AdBlockVpnService.ACTION_START
                }

                ContextCompat.startForegroundService(context, intent)
                protection = true

            } else {
                protection = false
            }
        }

    fun activateProtection() {

        val permissionIntent = VpnService.prepare(context)

        if (permissionIntent != null) {

            vpnPermissionLauncher.launch(permissionIntent)

        } else {

            val intent = Intent(
                context,
                AdBlockVpnService::class.java
            ).apply {
                action = AdBlockVpnService.ACTION_START
            }

            ContextCompat.startForegroundService(context, intent)
            protection = true
        }
    }

    fun deactivateProtection() {

        val intent = Intent(
            context,
            AdBlockVpnService::class.java
        ).apply {
            action = AdBlockVpnService.ACTION_STOP
        }

        context.startService(intent)
        protection = false
    }

    BackHandler(enabled = showBrowser) {
        showBrowser = false
    }

    if (showBrowser) {

        BrowserScreen(
            onHome = { showBrowser = false }
        )

    } else {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(24.dp))

                Text(
                    "ANTIADS AI",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    "Creado por Leonardo Suárez",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "PROTECCIÓN INTELIGENTE",
                    color = Blue,
                    fontSize = 13.sp,
                    letterSpacing = 3.sp
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .size(155.dp)
                        .background(
                            Panel,
                            RoundedCornerShape(100.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🛡️", fontSize = 82.sp)
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    if (protection) "PROTECCIÓN ACTIVADA"
                    else "PROTECCIÓN DESACTIVADA",
                    color = if (protection) Green else Color.LightGray,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (protection) {
                            deactivateProtection()
                        } else {
                            activateProtection()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (protection) {
                            Color(0xFF26364B)
                        } else {
                            Blue
                        }
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        if (protection) "DESACTIVAR PROTECCIÓN"
                        else "ACTIVAR PROTECCIÓN",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(15.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Panel
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            "PUBLICIDAD BLOQUEADA",
                            color = Blue,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            blockedCount.toString(),
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Consultas DNS bloqueadas",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { showBrowser = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        "🌐  NAVEGADOR",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "ANTIADS AI • VERSIÓN 1.0",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun BrowserScreen(onHome: () -> Unit) {

    var address by remember {
        mutableStateOf("https://jkanime.net/")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var progress by remember {
        mutableIntStateOf(0)
    }

    var webView by remember {
        mutableStateOf<WebView?>(null)
    }

    fun openAddress() {

        val text = address.trim()

        if (text.isEmpty()) return

        val url = when {

            text.startsWith("https://", true) ||
            text.startsWith("http://", true) -> text

            !text.contains(" ") && text.contains(".") ->
                "https://$text"

            else ->
                "https://www.google.com/search?q=" +
                    URLEncoder.encode(text, "UTF-8")
        }

        address = url
        webView?.loadUrl(url)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text("🛡️", fontSize = 24.sp)

            Spacer(Modifier.width(8.dp))

            Text(
                "ANTIADS",
                color = Blue,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.weight(1f))

            TextButton(onClick = onHome) {
                Text("INICIO", color = Color.White)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text("Buscar o escribir dirección")
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(
                    onGo = { openAddress() }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Blue
                )
            )

            Spacer(Modifier.width(5.dp))

            Button(
                onClick = { openAddress() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                )
            ) {
                Text("IR", color = Color.White)
            }
        }

        if (loading) {

            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Blue
            )
        }

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            factory = { ctx ->

                WebView(ctx).apply {

                    webView = this

                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.loadsImagesAutomatically = true

                    webViewClient = object : WebViewClient() {

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {

                            val scheme = request?.url?.scheme

                            return scheme != "http" && scheme != "https"
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            url: String?
                        ): Boolean {

                            val scheme = Uri.parse(url ?: "").scheme

                            return scheme != "http" && scheme != "https"
                        }

                        override fun onPageStarted(
                            view: WebView?,
                            url: String?,
                            favicon: android.graphics.Bitmap?
                        ) {

                            super.onPageStarted(view, url, favicon)

                            if (url != null) {
                                address = url
                            }

                            loading = true
                        }

                        override fun onPageFinished(
                            view: WebView?,
                            url: String?
                        ) {

                            super.onPageFinished(view, url, favicon = null)

                            if (url != null) {
                                address = url
                            }

                            loading = false

                            view?.evaluateJavascript(
                                BANNER_BLOCKER,
                                null
                            )
                        }
                    }

                    webChromeClient = object : WebChromeClient() {

                        override fun onProgressChanged(
                            view: WebView?,
                            newProgress: Int
                        ) {

                            progress = newProgress
                            loading = newProgress < 100
                        }

                        override fun onCreateWindow(
                            view: WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: Message?
                        ): Boolean {

                            return false
                        }
                    }

                    loadUrl("https://jkanime.net/")
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = { webView?.goBack() },
                enabled = webView?.canGoBack() == true
            ) {
                Text("◀", color = Color.White, fontSize = 20.sp)
            }

            TextButton(
                onClick = { webView?.goForward() },
                enabled = webView?.canGoForward() == true
            ) {
                Text("▶", color = Color.White, fontSize = 20.sp)
            }

            TextButton(onClick = { webView?.reload() }) {
                Text("↻", color = Blue, fontSize = 23.sp)
            }

            TextButton(onClick = onHome) {
                Text("⌂", color = Color.White, fontSize = 23.sp)
            }
        }
    }
}
