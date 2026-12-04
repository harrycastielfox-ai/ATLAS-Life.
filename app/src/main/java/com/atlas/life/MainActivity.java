package com.atlas.life;
import android.Manifest; import android.app.*; import android.content.*; import android.content.pm.PackageManager; import android.net.Uri; import android.os.*; import android.provider.Settings; import android.webkit.*;
public class MainActivity extends Activity {
 WebView web;
 @Override public void onCreate(Bundle b){ super.onCreate(b); AlarmScheduler.channels(this); web=new WebView(this); web.setBackgroundColor(0xff0c0d17); setContentView(web); WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setAllowFileAccessFromFileURLs(false); s.setAllowUniversalAccessFromFileURLs(false); web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}}); web.addJavascriptInterface(new Bridge(),"AtlasNative"); web.loadUrl("file:///android_asset/index.html"); }
 @Override public void onResume(){super.onResume(); AlarmScheduler.restore(this); if(web!=null) web.evaluateJavascript("window.refreshNative && window.refreshNative()",null);}
 class Bridge {
 @JavascriptInterface public void sync(String json){runOnUiThread(()->AlarmScheduler.replace(MainActivity.this,json));}
 @JavascriptInterface public String status(){boolean notify=Build.VERSION.SDK_INT<33||checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED; boolean exact=Build.VERSION.SDK_INT<31||getSystemService(AlarmManager.class).canScheduleExactAlarms(); return notify?(exact?"ready":"approx"):"off";}
 @JavascriptInterface public void enable(){runOnUiThread(()->{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);return;} if(Build.VERSION.SDK_INT>=31&&!getSystemService(AlarmManager.class).canScheduleExactAlarms()) {try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception ignored){}}else{AlarmScheduler.restore(MainActivity.this);}});}
 }
}