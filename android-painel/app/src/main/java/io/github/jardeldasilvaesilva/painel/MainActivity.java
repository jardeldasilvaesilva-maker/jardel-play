package io.github.jardeldasilvaesilva.painel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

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

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Notificacoes.criarCanal(this);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        web = new WebView(this);
        setContentView(web);
        configurar(web);
        web.loadUrl(PAINEL_URL);
    }

    private void configurar(WebView w) {
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
        w.setWebViewClient(new WebViewClient());
        w.setWebChromeClient(new WebChromeClient() {
            // Login Google do Firebase abre janela popup: mostra numa
            // caixinha por cima e fecha quando o login termina.
            @Override public boolean onCreateWindow(WebView view, boolean dialog,
                    boolean userGesture, Message resultMsg) {
                WebView popup = new WebView(MainActivity.this);
                configurar(popup);
                AlertDialog box = new AlertDialog.Builder(MainActivity.this)
                    .setView(popup)
                    .setNegativeButton("Fechar", (d, i) -> d.dismiss())
                    .create();
                popup.setWebChromeClient(new WebChromeClient() {
                    @Override public void onCloseWindow(WebView window) {
                        box.dismiss();
                    }
                });
                box.show();
                if (box.getWindow() != null) {
                    box.getWindow().setLayout(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                }
                WebView.WebViewTransport transport =
                    (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }
        });
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }
}
