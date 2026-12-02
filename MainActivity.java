package vn.giatoc.daiviet;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.net.Uri;
import android.webkit.*;
import android.view.View;
import android.view.WindowInsets;
import android.widget.TextView;
import android.graphics.Color;

public final class MainActivity extends Activity {
    private WebView web;
    private Uri origin;
    private boolean trusted(Uri u) {
        return u != null && "https".equalsIgnoreCase(u.getScheme()) && origin.getHost().equalsIgnoreCase(u.getHost()) && u.getPort()==origin.getPort() && u.getUserInfo()==null;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        origin=Uri.parse(BuildConfig.GAME_URL);
        if (!"https".equalsIgnoreCase(origin.getScheme()) || origin.getHost()==null || origin.getHost().endsWith(".invalid") || origin.getUserInfo()!=null) {
            TextView t=new TextView(this);t.setText("Chưa cấu hình địa chỉ game HTTPS. Sửa GAME_URL trong gradle.properties rồi build lại.");t.setTextSize(18);t.setPadding(32,48,32,32);setContentView(t);return;
        }
        web=new WebView(this);setContentView(web);
        web.setOnApplyWindowInsetsListener((v,insets)->{
            if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return WindowInsets.CONSUMED;}
            return insets;
        });
        web.requestApplyInsets();
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);
        CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req){return !trusted(req.getUrl());}
            @Override public void onReceivedError(WebView view,WebResourceRequest req,WebResourceError error){if(req.isForMainFrame()&&!isFinishing()) new AlertDialog.Builder(MainActivity.this).setTitle("Không thể kết nối game").setMessage("Kiểm tra mạng Internet và địa chỉ Worker.").setPositiveButton("Thử lại",(d,w)->web.loadUrl(BuildConfig.GAME_URL)).setNegativeButton("Đóng",null).show();}
        });
        if(state==null||web.restoreState(state)==null)web.loadUrl(BuildConfig.GAME_URL);
    }
    @Override protected void onSaveInstanceState(Bundle out){if(web!=null)web.saveState(out);super.onSaveInstanceState(out);}
    @Override protected void onPause(){if(web!=null){web.onPause();web.pauseTimers();CookieManager.getInstance().flush();}super.onPause();}
    @Override protected void onResume(){super.onResume();if(web!=null){web.resumeTimers();web.onResume();}}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack()){web.goBack();}else{new AlertDialog.Builder(this).setTitle("Thoát game?").setMessage("Tiến trình đã đồng bộ được giữ trên tài khoản.").setPositiveButton("Thoát",(d,w)->finish()).setNegativeButton("Ở lại",null).show();}}
    @Override protected void onDestroy(){if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
