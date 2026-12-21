package ar.athos.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
  // Dirección de la versión conectada de Athos (GitHub Pages)
  static final String URL = "https://maximiliano350cc.github.io/Athos-web/";
  static final int ELEGIR_FOTO = 1;
  WebView web;
  ValueCallback<Uri[]> fotoCallback;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(false);
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String h = u.getHost() == null ? "" : u.getHost();
        if (h.endsWith("github.io") || h.endsWith("supabase.co")) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
        return true;
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadData(
          "<html><body style='font-family:sans-serif;padding:32px;text-align:center;color:#1b2f4b'>"
          + "<h2>Sin conexión</h2><p>Athos necesita internet. Revisá la conexión y volvé a intentar.</p>"
          + "<p><a href='" + URL + "' style='color:#3157ff'>Reintentar</a></p></body></html>", "text/html; charset=utf-8", "utf-8");
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (fotoCallback != null) fotoCallback.onReceiveValue(null);
        fotoCallback = cb;
        try { startActivityForResult(p.createIntent(), ELEGIR_FOTO); }
        catch (Exception e) { fotoCallback = null; return false; }
        return true;
      }
    });
    if (b != null) web.restoreState(b); else web.loadUrl(URL);
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == ELEGIR_FOTO && fotoCallback != null) {
      fotoCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      fotoCallback = null;
    } else super.onActivityResult(req, res, data);
  }

  @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }

  @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
