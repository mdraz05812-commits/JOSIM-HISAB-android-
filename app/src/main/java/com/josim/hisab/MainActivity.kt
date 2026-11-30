package com.josim.hisab

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.view.ViewGroup
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        webView.addJavascriptInterface(AndroidBiometric(), "AndroidBiometric")

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class AndroidBiometric {

        @android.webkit.JavascriptInterface
        fun isBiometricAvailable(): Boolean {
            val manager = BiometricManager.from(this@MainActivity)
            return manager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            ) == BiometricManager.BIOMETRIC_SUCCESS
        }

        @android.webkit.JavascriptInterface
        fun authenticate() {
            runOnUiThread {
                val executor = ContextCompat.getMainExecutor(this@MainActivity)

                val prompt = BiometricPrompt(
                    this@MainActivity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            webView.evaluateJavascript(
                                "window.onNativeBiometricResult && window.onNativeBiometricResult(true);",
                                null
                            )
                        }

                        override fun onAuthenticationFailed() {
                            webView.evaluateJavascript(
                                "window.onNativeBiometricResult && window.onNativeBiometricResult(false);",
                                null
                            )
                        }

                        override fun onAuthenticationError(
                            errorCode: Int,
                            errString: CharSequence
                        ) {
                            webView.evaluateJavascript(
                                "window.onNativeBiometricResult && window.onNativeBiometricResult(false);",
                                null
                            )
                        }
                    }
                )

                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("JOSIM HISAB")
                    .setSubtitle("আপনার পরিচয় নিশ্চিত করুন")
                    .setNegativeButtonText("বাতিল")
                    .build()

                prompt.authenticate(info)
            }
        }
    }
}
