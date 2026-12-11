package com.example.ui.screens.education

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import java.net.URLEncoder

/**
 * In-app study portal & textbook viewer so students can inspect Wikipedia articles,
 * NCERT/DIKSHA resources, and official board syllabus pages without leaving WebNexus.
 * Includes Chromium render-process crash recovery and proper ViewGroup detachment on dispose.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppEduViewerScreen(
    initialTitle: String,
    initialUrl: String,
    onOpenExternal: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    var pageTitle by remember(initialTitle) { mutableStateOf(initialTitle) }
    var loadProgress by remember(initialUrl) { mutableIntStateOf(15) }
    var isLoading by remember(initialUrl) { mutableStateOf(true) }
    var hasRenderCrash by remember(initialUrl) { mutableStateOf(false) }
    var loadErrorNote by remember(initialUrl) { mutableStateOf<String?>(null) }
    var webViewInstanceKey by remember(initialUrl) { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val resolveRenderUrl: (String) -> String = { targetUrl ->
        val cleanPath = targetUrl.substringBefore("?").substringBefore("#").lowercase()
        if (cleanPath.endsWith(".pdf")) {
            val encoded = URLEncoder.encode(targetUrl, "UTF-8")
            "https://docs.google.com/gview?embedded=true&url=$encoded"
        } else {
            targetUrl
        }
    }

    BackHandler {
        val wv = webViewRef
        if (!hasRenderCrash && wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        // Top Browser Toolbar
        Surface(
            color = MidnightSurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val wv = webViewRef
                            if (!hasRenderCrash && wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .testTag("inapp_edu_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pageTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = VerifiedGreen,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = currentUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (hasRenderCrash || loadErrorNote != null) {
                                hasRenderCrash = false
                                loadErrorNote = null
                                isLoading = true
                                webViewInstanceKey++
                            } else {
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reload",
                            tint = ElectricCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = { onOpenExternal(currentUrl) },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("inapp_edu_external_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open in External Browser",
                            tint = ElectricCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (isLoading && !hasRenderCrash && loadProgress < 100) {
                    LinearProgressIndicator(
                        progress = { (loadProgress / 100f).coerceIn(0.05f, 1f) },
                        color = ElectricCyan,
                        trackColor = MidnightBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }
            }
        }

        // Embedded Educational WebView or Safe Crash Recovery View
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (hasRenderCrash || loadErrorNote != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = OfficialGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (hasRenderCrash) "Web Page Recovered Safely" else "Could Not Load Portal In-App",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = loadErrorNote
                                ?: "The embedded browser renderer reset to protect device memory. Reload here or open directly in your phone browser.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    hasRenderCrash = false
                                    loadErrorNote = null
                                    isLoading = true
                                    webViewInstanceKey++
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = MidnightBg
                                )
                            ) {
                                Text("Reload Page", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onOpenExternal(currentUrl) },
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                            ) {
                                Text("Open in Browser", color = ElectricCyan)
                            }
                        }
                    }
                }
            } else {
                key(webViewInstanceKey, initialUrl) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setBackgroundColor(0xFF0B1020.toInt())
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
                                }

                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.setSupportMultipleWindows(false)
                                settings.javaScriptCanOpenWindowsAutomatically = false
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                                setDownloadListener { downloadUrl, _, _, _, _ ->
                                    if (!downloadUrl.isNullOrBlank()) {
                                        onOpenExternal(downloadUrl)
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        loadProgress = newProgress
                                        isLoading = newProgress < 100
                                    }

                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        if (!title.isNullOrBlank()) {
                                            pageTitle = title
                                        }
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val nextUrl = request?.url?.toString().orEmpty()
                                        val scheme = request?.url?.scheme?.lowercase().orEmpty()
                                        val cleanPath = nextUrl.substringBefore("?").substringBefore("#").lowercase()
                                        return when {
                                            (scheme == "https" || scheme == "http") && cleanPath.endsWith(".pdf") -> {
                                                currentUrl = nextUrl
                                                view?.loadUrl(resolveRenderUrl(nextUrl))
                                                true
                                            }
                                            scheme == "https" || scheme == "http" -> {
                                                currentUrl = nextUrl
                                                false
                                            }
                                            else -> {
                                                if (nextUrl.isNotBlank()) onOpenExternal(nextUrl)
                                                true
                                            }
                                        }
                                    }

                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        loadErrorNote = null
                                        if (!url.isNullOrBlank() && !url.startsWith("https://docs.google.com/gview")) {
                                            currentUrl = url
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        if (!url.isNullOrBlank() && !url.startsWith("https://docs.google.com/gview")) {
                                            currentUrl = url
                                        }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                            loadErrorNote = "Unable to connect to $currentUrl. Check your internet or tap 'Open in Browser'."
                                        }
                                    }

                                    @SuppressLint("NewApi")
                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        // Return true so Chromium renderer crash (-1 / OOM / GPU reset)
                                        // never terminates the WebNexus host app process.
                                        view?.let { deadView ->
                                            deadView.stopLoading()
                                            deadView.webChromeClient = null
                                            (deadView.parent as? ViewGroup)?.removeView(deadView)
                                            deadView.removeAllViews()
                                            deadView.destroy()
                                        }
                                        webViewRef = null
                                        isLoading = false
                                        hasRenderCrash = true
                                        return true
                                    }
                                }

                                webViewRef = this
                                loadUrl(resolveRenderUrl(initialUrl))
                            }
                        },
                        onRelease = { wv ->
                            wv.stopLoading()
                            wv.webChromeClient = null
                            wv.webViewClient = WebViewClient()
                            (wv.parent as? ViewGroup)?.removeView(wv)
                            wv.removeAllViews()
                            wv.destroy()
                            if (webViewRef === wv) {
                                webViewRef = null
                            }
                        }
                    )
                }
            }
        }
    }
}
