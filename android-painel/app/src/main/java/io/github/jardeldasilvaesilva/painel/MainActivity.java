package io.github.jardeldasilvaesilva.painel;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;

/**
 * Aplicativo do Painel do Jardel: abre o painel publicado em tela cheia.
 * Alertas ao vivo funcionam com o painel aberto (toast/som na pagina).
 * Push com o app fechado exige FCM + permissao + backend: estrutura
 * pronta em Notificacoes.java, ainda nao ligado.
 */
public class MainActivity extends Activity {
    static final String PAINEL_URL =
        "https://jardeldasilvaesilva-maker.github.io/jardel-play/painel.html";

    private WebView web;
    private WebView popup;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Notificacoes.criarCanal(this);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            | WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED);
        web = new WebView(this);
        setContentView(web);
        configurar(web);
        web.loadUrl(PAINEL_URL);
    }

    private void configurar(WebView w) {
        w.setFocusable(true);
        w.setFocusableInTouchMode(true);
        w.requestFocus();
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
        w.addJavascriptInterface(new Object(){
            @JavascriptInterface public int apkVersionCode(){return ApkUpdater.versionCode(MainActivity.this);}
            @JavascriptInterface public void updateApk(String url){
                ApkUpdater.downloadAndInstall(MainActivity.this,url,(pct,st)->runOnUiThread(()->
                    w.evaluateJavascript("window.__apkUpd&&__apkUpd("+pct+",'"+st+"')",null)));}
        },"AndroidBridge");
        w.setWebViewClient(new WebViewClient());
        w.setWebChromeClient(new WebChromeClient() {
            // Login Google do Firebase abre janela popup. Dentro de
            // AlertDialog o teclado nao abria no aparelho: o popup
            // substitui o conteudo em tela cheia, com foco/teclado,
            // e ao fechar restaura a web principal.
            @Override public boolean onCreateWindow(WebView view, boolean dialog,
                    boolean userGesture, Message resultMsg) {
                popup = new WebView(MainActivity.this);
                popup.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
                configurar(popup);
                setContentView(popup);
                popup.requestFocus();
                popup.post(() -> {
                    popup.requestFocus();
                    InputMethodManager imm = (InputMethodManager)
                        getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(popup,
                        InputMethodManager.SHOW_IMPLICIT);
                });
                WebView.WebViewTransport transport =
                    (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }
            @Override public void onCloseWindow(WebView window) {
                if (window == popup) fecharPopup();
            }
        });
    }

    private void fecharPopup() {
        if (popup == null) return;
        WebView p = popup;
        popup = null;
        setContentView(web);
        web.requestFocus();
        p.destroy();
    }

    @Override public void onBackPressed() {
        if (popup != null) {
            if (popup.canGoBack()) popup.goBack();
            else fecharPopup();
        } else if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        if (popup != null) popup.onResume();
        else if (web != null) web.onResume();
    }

    @Override protected void onPause() {
        if (popup != null) popup.onPause();
        else if (web != null) web.onPause();
        super.onPause();
    }
}
