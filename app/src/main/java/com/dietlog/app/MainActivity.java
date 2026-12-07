package com.dietlog.app;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 웹 화면(assets/index.html)을 띄우는 단일 화면 앱.
 * 웹 화면에서 할 수 없는 두 가지를 네이티브로 처리한다.
 *  1) 식약처 API 호출 (브라우저의 CORS 제한을 피하기 위해 앱이 대신 요청)
 *  2) 운동 결과 이미지를 갤러리(Pictures/다이어트기록)에 저장
 */
public class MainActivity extends Activity {

    private static final String HOST = "appassets.androidplatform.net";
    private WebView web;
    private final ExecutorService io = Executors.newFixedThreadPool(2);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);   // localStorage에 기록 저장
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }
        });

        web.addJavascriptInterface(new Bridge(), "Android");

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl("https://" + HOST + "/assets/index.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // 팝업이 열려 있거나 다른 탭이면 웹 화면이 먼저 처리하고, 아니면 앱 종료
        web.evaluateJavascript("(window.__back&&window.__back())||false", value -> {
            if (!"true".equals(value)) MainActivity.super.onBackPressed();
        });
    }

    @Override
    protected void onDestroy() {
        io.shutdownNow();
        web.destroy();
        super.onDestroy();
    }

    private static String readAll(InputStream in) throws Exception {
        if (in == null) return "";
        try (InputStream is = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    private class Bridge {

        /** 결과는 window.__nativeCb(id, ok, body) 로 돌려준다. https 주소만 허용. */
        @JavascriptInterface
        public void httpGet(final int id, final String url) {
            io.execute(() -> {
                boolean ok = false;
                String body;
                HttpURLConnection c = null;
                try {
                    if (url == null || !url.startsWith("https://apis.data.go.kr/")) {
                        throw new IllegalArgumentException("허용되지 않은 주소");
                    }
                    c = (HttpURLConnection) new URL(url).openConnection();
                    c.setConnectTimeout(10000);
                    c.setReadTimeout(15000);
                    c.setRequestProperty("Accept", "application/json");
                    int code = c.getResponseCode();
                    body = readAll(code < 400 ? c.getInputStream() : c.getErrorStream());
                    ok = code < 400;
                    if (!ok && body.isEmpty()) body = "HTTP " + code;
                } catch (Exception e) {
                    body = e.getMessage() == null ? e.toString() : e.getMessage();
                } finally {
                    if (c != null) c.disconnect();
                }
                final String js = "window.__nativeCb&&window.__nativeCb(" + id + "," + ok + "," + JSONObject.quote(body) + ")";
                runOnUiThread(() -> web.evaluateJavascript(js, null));
            });
        }

        /** base64 PNG를 갤러리 Pictures/다이어트기록 폴더에 저장. 성공 시 "ok". */
        @JavascriptInterface
        public String saveImage(String base64, String fileName) {
            try {
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/다이어트기록");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return "저장 위치를 만들 수 없어요";
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) return "파일을 열 수 없어요";
                    out.write(data);
                }
                return "ok";
            } catch (Exception e) {
                return e.getMessage() == null ? e.toString() : e.getMessage();
            }
        }
    }
}
