/*
 * SPDX-FileCopyrightText: 2025-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.basicsync.settings

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.http.SslCertificate
import android.net.http.SslError
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.Settings
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.chiller3.basicsync.BuildConfig
import com.chiller3.basicsync.Permissions
import com.chiller3.basicsync.R
import com.chiller3.basicsync.extension.DOCUMENTSUI_AUTHORITY
import com.chiller3.basicsync.extension.DOCUMENTSUI_PRIMARY_ID
import com.chiller3.basicsync.extension.toSingleLineString
import com.chiller3.basicsync.syncthing.SyncthingSafClient
import com.chiller3.basicsync.syncthing.SyncthingService
import com.chiller3.basicsync.ui.AppScreen
import com.chiller3.basicsync.ui.PreferenceDefaults
import java.io.ByteArrayInputStream
import java.io.IOException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

private const val TAG = "WebUiScreen"

private fun loadDer(data: ByteArray): X509Certificate {
    val cf = CertificateFactory.getInstance("X.509")

    ByteArrayInputStream(data).use { stream ->
        return cf.generateCertificate(stream) as X509Certificate
    }
}

private fun jsEscape(s: String) = buildString {
    // Our strings are small enough where we can just go the ultra-safe route and use
    // Unicode escaping for every code point.
    for (c in s.chars()) {
        append("\\u{")
        append(c.toHexString())
        append('}')
    }
}

private data class SnackbarAlert(@StringRes val id: Int, val error: String?)

@Composable
fun WebUiScreen(
    onClose: () -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val isTv = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) }
    val edgeToEdge = remember {
        !isTv && run {
            val majorVersion = WebView.getCurrentWebViewPackage()
                ?.versionName
                ?.substringBefore('.')
                ?.toIntOrNull()
            Log.d(TAG, "WebView major version: $majorVersion")

            // https://developer.android.com/develop/ui/views/layout/webapps/understand-window-insets#feature-compatibility
            if (majorVersion != null) majorVersion >= 144 else true
        }
    }

    // We intentionally do not use WebView.saveState() and WebView.restoreState(). It only supports
    // saving the back/forward history, which is pointless for the Syncthing web UI because it is an
    // SPA that is always at the same URL.
    val webView = remember { WebView(context) }
    LifecycleResumeEffect(Unit) {
        webView.onResume()
        webView.resumeTimers()

        onPauseOrDispose {
            webView.onPause()
            webView.pauseTimers()
        }
    }

    var guiUri by remember { mutableStateOf<Uri?>(null) }
    var guiCert by remember { mutableStateOf<X509Certificate?>(null) }
    rememberServiceEventWatcher(
        listener = object : ServiceEventListener() {
            override fun onExitRequested(watcher: ServiceEventWatcher) = onExit()

            override fun onRunStateChanged(
                watcher: ServiceEventWatcher,
                state: SyncthingService.ServiceState,
            ) {
                if (!state.runState.webUiAvailable) {
                    onClose()
                }

                if (webView.url == null) {
                    watcher.runWithBinder { it.requestGuiInfo() }
                }
            }

            override fun onGuiReady(
                watcher: ServiceEventWatcher,
                address: String,
                cert: ByteArray,
            ) {
                guiUri = address.toUri()
                guiCert = loadDer(cert)

                webView.loadUrl(address, emptyMap())
            }
        },
    )

    fun isGuiUri(uri: Uri): Boolean {
        val guiUri = guiUri ?: return false

        return uri.scheme == guiUri.scheme && uri.host == guiUri.host && uri.port == guiUri.port
    }

    fun onFolderSelected(type: String, path: String) {
        webView.evaluateJavascript("onFolderSelected(\"${jsEscape(type)}\", \"${jsEscape(path)}\");") {}
    }

    fun onDeviceIdScanned(deviceId: String) {
        webView.evaluateJavascript("onDeviceIdScanned(\"${jsEscape(deviceId)}\");") {}
    }

    fun bridgeInit(isTv: Boolean, edgeToEdge: Boolean) {
        webView.evaluateJavascript("bridgeInit($isTv, $edgeToEdge);") {}
    }

    fun closeAllDropdowns() {
        webView.evaluateJavascript("closeAllDropdowns();") {}
    }

    fun closeTopModal() {
        webView.evaluateJavascript("closeTopModal();") {}
    }

    var dropdownsOpen by remember { mutableIntStateOf(0) }
    var modalsOpen by remember { mutableIntStateOf(0) }
    var hasBrowserHistory by remember { mutableStateOf(false) }
    BackHandler(
        enabled = dropdownsOpen > 0 || modalsOpen > 0 || hasBrowserHistory,
        onBack = {
            if (dropdownsOpen > 0) {
                closeAllDropdowns()
            } else if (modalsOpen > 0) {
                closeTopModal()
            } else if (hasBrowserHistory) {
                webView.goBack()
            }
        },
    )

    val requestQrScanner = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            onDeviceIdScanned(it.data?.getStringExtra(QrScannerActivity.EXTRA_DATA)!!)
        }
    }

    // The dialogs intentionally do not use rememberSaveable because the WebView would reload anyway
    // if the Activity was recreated.
    var showStorageTypeDialog by remember { mutableStateOf(false) }
    var showFolderPickerDialog by remember { mutableStateOf<FolderPickerLocation?>(null) }
    var existingFolderPath by remember { mutableStateOf<String?>(null) }

    fun showFolderPicker(alwaysClearExisting: Boolean): Boolean {
        val havePermissions = Permissions.haveLocalStorage(context)

        if (havePermissions) {
            showFolderPickerDialog = existingFolderPath
                ?.let(FolderPickerLocation::Path)
                ?: FolderPickerLocation.Default
        }

        if (havePermissions || alwaysClearExisting) {
            existingFolderPath = null
        }

        return havePermissions
    }

    val requestPermissionActivity = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        showFolderPicker(true)
    }

    val requestPermissionsRequired = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted.all { it.value }) {
            showFolderPicker(true)
        } else {
            requestPermissionActivity.launch(Permissions.getAppInfoIntent(context))
        }
    }

    val requestSafTree = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            SyncthingService.persistSafPermissions(context, it)

            onFolderSelected("saf", SyncthingService.encodeSafUri(it))
        }

        existingFolderPath = null
    }

    if (showStorageTypeDialog) {
        StorageChoiceDialog(
            onSelect = { type ->
                when (type) {
                    StorageChoice.LOCAL -> {
                        if (showFolderPicker(false)) {
                            // Already have permissions.
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                "package:${BuildConfig.APPLICATION_ID}".toUri(),
                            )

                            requestPermissionActivity.launch(intent)
                        } else {
                            requestPermissionsRequired.launch(Permissions.LEGACY_STORAGE)
                        }
                    }
                    StorageChoice.SAF -> {
                        requestSafTree.launch(existingFolderPath?.toUri())
                        existingFolderPath = null
                    }
                }

                showStorageTypeDialog = false
            },
            onDismiss = {
                showStorageTypeDialog = false
                existingFolderPath = null
            },
        )
    }

    showFolderPickerDialog?.let { location ->
        FolderPickerDialog(
            initialLocation = location,
            onSelect = { shortPath ->
                onFolderSelected("basic", shortPath)
                showFolderPickerDialog = null
            },
            onDismiss = {
                showFolderPickerDialog = null
            },
        )
    }

    @Suppress("unused")
    val webViewInterface = remember {
        object {
            @JavascriptInterface
            fun getTranslation(id: String) = when (id) {
                "select_folder" -> resources.getString(R.string.web_ui_select_folder)
                "scan_qr_code" -> resources.getString(R.string.web_ui_scan_qr_code)
                else -> throw IllegalArgumentException("Unknown string ID: $id")
            }

            @JavascriptInterface
            fun openFolderPicker(filesystemType: String, path: String) {
                showStorageTypeDialog = true

                if (path.isNotEmpty()) {
                    when (filesystemType) {
                        "basic" -> existingFolderPath = path
                        "saf" -> {
                            // DocumentsUI does not support tree URIs for EXTRA_INITIAL_URI.
                            val treeUri = SyncthingService.decodeSafUri(path).first
                            try {
                                existingFolderPath = DocumentsContract.buildDocumentUri(
                                    treeUri.authority,
                                    SyncthingSafClient.getNarrowestDocumentId(treeUri),
                                ).toString()
                            } catch (e: IllegalArgumentException) {
                                Log.w(TAG, "Invalid initial URI: $treeUri", e)
                            }
                        }
                        else -> Log.w(TAG, "Ignoring unrecognized filesystem type: $filesystemType")
                    }
                }
            }

            @JavascriptInterface
            fun scanQrCode() {
                requestQrScanner.launch(Intent(context, QrScannerActivity::class.java))
            }

            @JavascriptInterface
            fun onDropdownsOpenChanged(count: Int) {
                dropdownsOpen = count
            }

            @JavascriptInterface
            fun onModalsOpenChanged(count: Int) {
                modalsOpen = count
            }
        }
    }

    var showAlert by remember { mutableStateOf<SnackbarAlert?>(null) }
    var showErrorDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    val webViewClient = remember {
        object : WebViewClient() {
            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                try {
                    if (!isGuiUri(error.url.toUri())) {
                        throw IllegalStateException("Connecting to non-GUI URL: $error")
                    }

                    val cert = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        error.certificate.x509Certificate
                    } else {
                        val bundle = SslCertificate.saveState(error.certificate)
                        loadDer(bundle.getByteArray("x509-certificate")!!)
                    }
                    if (cert == null) {
                        throw IOException("Server did not present a certificate")
                    }

                    // SslError can report multiple errors, but it doesn't seem to always do so. For
                    // example, a self-signed certificate with notBefore after the current time only
                    // results in only SSL_IDMISMATCH without SSL_UNTRUSTED or SSL_NOTYETVALID.
                    // SslErrorHandler.proceed() also results in WebView skipping other TLS checks,
                    // so we have to perform all validation explicitly.
                    //
                    // Currently, that is pinning the leaf certificate to the certificate that the
                    // service was started with and checking notBefore and notAfter. commonName and
                    // subjectAltNames are intentionally ignored due to the nature of how Syncthing
                    // is accessed. We rely solely on certificate pinning to ensure we connect to
                    // the desired Syncthing instance.
                    if (cert != guiCert) {
                        throw IOException("Does not match pinned certificate: $cert != $guiCert")
                    }

                    cert.checkValidity()

                    @SuppressLint("WebViewClientOnReceivedSslError")
                    handler.proceed()
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to validate GUI certificate", e)
                    handler.cancel()

                    showAlert = SnackbarAlert(R.string.alert_tls_error, e.toSingleLineString())
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url

                if (isGuiUri(uri)) {
                    return false
                } else {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: ActivityNotFoundException) {
                        showAlert = SnackbarAlert(R.string.alert_browser_not_found, null)
                    }
                    return true
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                val script = resources.openRawResource(R.raw.webview_bridge).reader().use {
                    it.readText()
                }

                view.evaluateJavascript(script) {}

                Log.d(TAG, "Initializing bridge: isTv=$isTv, edgeToEdge=$edgeToEdge")
                bridgeInit(isTv, edgeToEdge)

                loading = false
            }

            override fun onLoadResource(view: WebView, url: String) {
                val uri = url.toUri()

                if (isGuiUri(uri) && uri.path == "/rest/debug/support") {
                    // We don't support downloading. DownloadListener is a terrible API that doesn't
                    // support reading the response to the current request. Using that to feed the
                    // download URL to download manager would cause two support bundles to be
                    // created. Instead, we'll just open the directory containing the support
                    // bundles. Since AOSP's FileSystemProvider uses inotify to notify clients to
                    // refresh, it doesn't matter that we open the file manager before the HTTP
                    // request completes.
                    try {
                        val externalDir = Environment.getExternalStorageDirectory()
                        val filesDir = context.getExternalFilesDir(null)!!
                        val relPath = filesDir.relativeTo(externalDir)
                        val uri = DocumentsContract.buildDocumentUri(
                            DOCUMENTSUI_AUTHORITY,
                            "$DOCUMENTSUI_PRIMARY_ID:$relPath",
                        )
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "vnd.android.document/directory")
                        }

                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        showAlert = SnackbarAlert(R.string.alert_documentsui_not_found, null)
                    }
                }
            }

            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                hasBrowserHistory = view.canGoBack()
            }
        }
    }

    val webChromeClient = remember {
        object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                /*
                 * Chromium sends console messages to its own logger by default [0]. On Android,
                 * high severity log messages get sent to both logcat and stderr [1]. Due to
                 * gomobile hijacking stderr [2] to send output to logcat, this causes the log
                 * message to be duplicated. We'll just consume the message and log ourselves to
                 * work around this.
                 *
                 * [0] https://source.chromium.org/chromium/chromium/src/+/main:components/headless/console_message_logger/headless_console_message_logger.cc;l=28-50;drc=aaa5ca21ac213cc0a868a387868764f63dc5e45f
                 * [1] https://source.chromium.org/chromium/chromium/src/+/main:base/logging.cc;l=807-865;drc=0b1e750672ddd755453dbbeec5ce9ef50c879e08
                 * [2] https://github.com/golang/mobile/blob/8b95e45f8d3e224183cc3d760609cef9896e498c/internal/mobileinit/mobileinit_android.go#L78-L81
                 */

                val logLevel = when (consoleMessage.messageLevel()) {
                    ConsoleMessage.MessageLevel.TIP, ConsoleMessage.MessageLevel.LOG -> Log.INFO
                    ConsoleMessage.MessageLevel.WARNING -> Log.WARN
                    ConsoleMessage.MessageLevel.ERROR -> Log.ERROR
                    ConsoleMessage.MessageLevel.DEBUG -> Log.DEBUG
                }

                val sourceId = consoleMessage.sourceId()
                val lineNumber = consoleMessage.lineNumber()
                val message = consoleMessage.message()

                Log.println(logLevel, "SyncthingJs", "[$sourceId:$lineNumber] $message")
                return true
            }
        }
    }

    AppScreen(
        fullScreenContent = true,
        contentWindowInsets = if (edgeToEdge) {
            ScaffoldDefaults.contentWindowInsets
        } else {
            ScaffoldDefaults.contentWindowInsets.union(WindowInsets.ime)
        },
    ) { params ->
        AndroidView(
            factory = {
                webView.apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )

                    settings.apply {
                        // All required assets are served locally from the daemon.
                        allowContentAccess = false
                        allowFileAccess = false
                        cacheMode = WebSettings.LOAD_NO_CACHE

                        // The web UI does not work at all without JavaScript.
                        @SuppressLint("SetJavaScriptEnabled")
                        javaScriptEnabled = true

                        // The web UI uses localStorage for a few things.
                        domStorageEnabled = true

                        // The NARROW_COLUMNS default is deprecated since API 29.
                        layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
                    }

                    // Android Studio's lint is broken when using remember { ... }.
                    @SuppressLint("JavascriptInterface")
                    addJavascriptInterface(webViewInterface, "BasicSync")

                    this.webViewClient = webViewClient
                    this.webChromeClient = webChromeClient
                }
            },
            onRelease = {
                it.destroy()
            },
            // We don't use AnimatedVisibility nor AnimatedContent because the WebView needs to load
            // immediately and stay loaded. Instead, the loading spinner will just be a full screen
            // overlay.
            modifier = if (edgeToEdge) {
                Modifier
            } else {
                Modifier.padding(paddingValues = params.contentPadding)
            },
        )

        AnimatedVisibility(
            visible = loading,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(PreferenceDefaults.containerColor),
            ) {
                CircularWavyProgressIndicator()
            }
        }

        showAlert?.let { alert ->
            val latestOnClose by rememberUpdatedState(onClose)

            LaunchedEffect(Unit) {
                // Snack bars are not focusable on TVs, so just show the dialog directly.
                if (isTv) {
                    showErrorDialog = alert.error
                }

                val result = params.snackbarHostState.showSnackbar(
                    message = resources.getString(alert.id),
                    actionLabel = if (isTv) {
                        null
                    } else {
                        alert.error?.let { resources.getString(R.string.action_details) }
                    },
                    withDismissAction = !isTv,
                )
                showAlert = null

                when (result) {
                    SnackbarResult.Dismissed -> {
                        if (!isTv && alert.error != null) {
                            latestOnClose()
                        }
                    }
                    SnackbarResult.ActionPerformed -> {
                        showErrorDialog = alert.error
                    }
                }
            }
        }

        showErrorDialog?.let { message ->
            ErrorDetailsDialog(
                message = message,
                onDismiss = {
                    showErrorDialog = null
                    onClose()
                },
                showCopy = !isTv,
            )
        }
    }
}
