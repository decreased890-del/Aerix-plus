/*
 * Zalith Launcher 2 — Aerix Launcher plus (Aerix Plus home, Nemesis layout)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.aerix

import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import org.json.JSONObject

/**
 * The Aerix Plus home screen: the Nemesis launcher layout, copied 1:1 and renamed
 * (see `docs/aerix-plus-launcher.html`, the exact same file shipped in
 * `assets/aerix/aerix-plus-launcher.html`). Hosting the original HTML/CSS/JS in a
 * WebView is what makes the match exact: the WebGL cherry-grove shader over the
 * background image + mask, the falling pixel petals, the pointer-tilt 3D stage,
 * the white boxes with red corner squares, the pixel icons/textures and the
 * Monocraft subset font all render with the same code as the reference page.
 *
 * The page is not a mock, though: a small bridge (`window.AerixBridge`, only
 * present inside the app) forwards taps to the real launcher actions, and the
 * account box / version row are overwritten with the signed-in account and the
 * selected instance via `window.AerixSetStatus(...)`. In a browser there is no
 * bridge and the page behaves exactly like the standalone original.
 */
@Composable
fun AerixNemesisHome(
    versions: List<Version>,
    currentVersion: Version?,
    actions: AerixActions,
    onOpenTab: (AerixRoute) -> Unit
) {
    val context = LocalContext.current
    val latestActions by rememberUpdatedState(actions)
    val latestOnOpenTab by rememberUpdatedState(onOpenTab)
    val latestVersion by rememberUpdatedState(currentVersion)
    val currentAccount by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()

    var webView by remember { mutableStateOf<WebView?>(null) }

    fun statusScript(): String {
        val account = currentAccount
        val accountName = account?.username?.takeIf { it.isNotBlank() } ?: "No account"
        val accountType = account?.accountType?.tag
        val accountSub = when {
            account == null -> "Tap to add account"
            accountType == "Microsoft" -> "Online · Microsoft"
            else -> "Offline · ${accountType ?: "Local"}"
        }
        val version = currentVersion
        val versionLabel = when {
            version == null -> "No instance yet"
            else -> {
                val loader = AerixData.loaderLabel(version)
                val minecraft = AerixData.minecraftVersion(version)
                if (loader == "Vanilla") minecraft else "$loader $minecraft"
            }
        }
        val payload = JSONObject()
            .put("accountName", accountName)
            .put("accountSub", accountSub)
            .put("versionLabel", versionLabel)
        return "window.AerixSetStatus&&window.AerixSetStatus($payload);"
    }

    // Push real account/version data whenever it changes (the page guards against
    // being called before its helper script has run).
    LaunchedEffect(currentVersion, currentAccount, versions) {
        webView?.evaluateJavascript(statusScript(), null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                stopLoading()
                loadUrl("about:blank")
                removeAllViews()
                destroy()
            }
            webView = null
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            WebView(context).apply {
                // Sky colour behind the canvas while the shader warms up (CSS #root bg).
                setBackgroundColor(android.graphics.Color.parseColor("#7fb8ff"))
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true

                val hostView = this
                val bridge = object {
                    @JavascriptInterface
                    fun nativeGo(dest: String) {
                        // JS-bridge calls arrive off the UI thread: hop back before
                        // touching navigation state.
                        hostView.post {
                            when (dest) {
                                "settings" -> latestOnOpenTab.value(AerixRoute.SETTINGS)
                                "versions" -> latestOnOpenTab.value(AerixRoute.LIBRARY)
                                "mods" -> latestOnOpenTab.value(AerixRoute.MODS)
                                "skins" -> latestActions.value.openAccountsUpstream()
                                "servers" -> latestOnOpenTab.value(AerixRoute.SERVERS)
                                "shaders" -> {
                                    val version = latestVersion.value
                                    if (version != null) {
                                        latestActions.value.openVersionPage(
                                            version,
                                            AerixVersionPage.SHADERS
                                        )
                                    } else {
                                        latestOnOpenTab.value(AerixRoute.LIBRARY)
                                    }
                                }

                                "shots" -> latestOnOpenTab.value(AerixRoute.SCREENSHOTS)
                                "console" -> latestOnOpenTab.value(AerixRoute.LOGS)
                                "files" -> latestActions.value.openFiles()
                                "accounts" -> latestOnOpenTab.value(AerixRoute.ACCOUNTS)
                                else -> Unit
                            }
                        }
                    }

                    @JavascriptInterface
                    fun nativeLaunch() {
                        hostView.post {
                            val version = latestVersion.value
                            if (version != null) {
                                latestActions.value.launch(version)
                            } else {
                                latestOnOpenTab.value(AerixRoute.LIBRARY)
                            }
                        }
                    }
                }
                addJavascriptInterface(bridge, "AerixBridge")

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.evaluateJavascript(statusScript(), null)
                    }
                }

                loadUrl("file:///android_asset/aerix/aerix-plus-launcher.html")
                webView = this
            }
        }
    )
}
