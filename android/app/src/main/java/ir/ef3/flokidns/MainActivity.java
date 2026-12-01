package ir.ef3.flokidns;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.VpnService;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private static final int VPN_REQUEST = 1001;
    private WebView web;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.setBackgroundColor(0xff080b12);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class Bridge {
        @JavascriptInterface
        public void stopVpn() {
            runOnUiThread(() -> stopService(new Intent(MainActivity.this, TestVpnService.class)));
        }

        @JavascriptInterface
        public boolean requestVpn() {
            final boolean[] alreadyAuthorized = {false};
            runOnUiThread(() -> {
                Intent consent = VpnService.prepare(MainActivity.this);
                if (consent != null) {
                    try {
                        startActivityForResult(consent, VPN_REQUEST);
                    } catch (Exception e) {
                        if (web != null) web.evaluateJavascript("document.getElementById('monitorStatus').textContent='امکان نمایش مجوز VPN وجود ندارد';", null);
                    }
                } else {
                    startTestVpn();
                    alreadyAuthorized[0] = true;
                }
            });
            // The consent screen is asynchronous; JS starts monitoring only if already authorized.
            return alreadyAuthorized[0];
        }

        @JavascriptInterface
        public int probeDns(String host, String queryType) {
            DatagramSocket socket = null;
            try {
                InetAddress server = InetAddress.getByName(host.trim());
                int type = "AAAA".equalsIgnoreCase(queryType) ? 28 : 1;
                byte[] query = makeQuery(type);
                socket = new DatagramSocket();
                socket.setSoTimeout(1800);
                socket.connect(new InetSocketAddress(server, 53));
                long start = System.nanoTime();
                socket.send(new DatagramPacket(query, query.length));
                byte[] buffer = new byte[512];
                DatagramPacket response = new DatagramPacket(buffer, buffer.length);
                socket.receive(response);
                return (int) TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            } catch (Exception e) {
                return -1;
            } finally {
                if (socket != null) socket.close();
            }
        }
    }

    private byte[] makeQuery(int type) {
        byte[] name = {3, 'w', 'w', 'w', 7, 'e', 'x', 'a', 'm', 'p', 'l', 'e', 3, 'c', 'o', 'm', 0};
        byte[] query = new byte[12 + name.length + 4];
        query[0] = 0x12;
        query[1] = 0x34;
        query[2] = 1;
        query[5] = 1;
        System.arraycopy(name, 0, query, 12, name.length);
        int p = 12 + name.length;
        query[p] = (byte) (type >> 8);
        query[p + 1] = (byte) type;
        query[p + 3] = 1;
        return query;
    }

    private void startTestVpn() {
        try {
            startService(new Intent(this, TestVpnService.class));
        } catch (Exception e) {
            if (web != null) web.evaluateJavascript("document.getElementById('monitorStatus').textContent='خطا در شروع VPN آزمایشی';", null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VPN_REQUEST) {
            if (resultCode == RESULT_OK) {
                startTestVpn();
                if (web != null) web.post(() -> web.evaluateJavascript(
                    "window.startMonitorFromNative&&window.startMonitorFromNative()", null));
            } else if (web != null) {
                web.post(() -> web.evaluateJavascript(
                    "document.getElementById('monitorStatus').textContent='مجوز VPN لغو شد';", null));
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.removeJavascriptInterface("AndroidBridge");
            web.destroy();
            web = null;
        }
        stopService(new Intent(this, TestVpnService.class));
        super.onDestroy();
    }
}
