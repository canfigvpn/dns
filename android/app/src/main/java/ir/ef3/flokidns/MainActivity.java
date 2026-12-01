package ir.ef3.flokidns;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.setBackgroundColor(0xff090d15);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        web.addJavascriptInterface(new AppBridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    class AppBridge {
        @JavascriptInterface public String getInstalledApps() {
            JSONArray arr = new JSONArray();
            PackageManager pm = getPackageManager();
            for (ApplicationInfo info : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
                try {
                    JSONObject item = new JSONObject();
                    item.put("packageName", info.packageName);
                    item.put("name", pm.getApplicationLabel(info).toString());
                    item.put("isGame", (info.flags & ApplicationInfo.FLAG_IS_GAME) != 0);
                    arr.put(item);
                } catch (Exception ignored) {}
            }
            return arr.toString();
        }
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
