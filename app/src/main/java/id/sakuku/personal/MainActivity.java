package id.sakuku.personal;

import androidx.fragment.app.FragmentActivity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;

public class MainActivity extends FragmentActivity {
    private WebView web;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.setWebViewClient(new WebViewClient());
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new NativeBridge(), "SakuKuNative");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }
    private class NativeBridge {
        @JavascriptInterface public boolean isBiometricAvailable() {
            int result = BiometricManager.from(MainActivity.this).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_WEAK);
            return result == BiometricManager.BIOMETRIC_SUCCESS;
        }
        @JavascriptInterface public void authenticateBiometric() {
            runOnUiThread(() -> {
                Executor executor = ContextCompat.getMainExecutor(MainActivity.this);
                BiometricPrompt prompt = new BiometricPrompt(MainActivity.this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            web.evaluateJavascript("window.onBiometricResult && window.onBiometricResult(true)", null);
                        }
                        @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                            super.onAuthenticationError(errorCode, errString);
                            web.evaluateJavascript("window.onBiometricResult && window.onBiometricResult(false)", null);
                        }
                        @Override public void onAuthenticationFailed() {
                            super.onAuthenticationFailed();
                        }
                    });
                BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Buka SakuKu")
                    .setSubtitle("Verifikasi sidik jari atau biometrik perangkat")
                    .setNegativeButtonText("Gunakan PIN")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                    .build();
                prompt.authenticate(info);
            });
        }
    }
}
