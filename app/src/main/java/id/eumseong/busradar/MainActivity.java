package id.eumseong.busradar;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.PowerManager;
import android.provider.Settings;
import android.os.Message;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.GeolocationPermissions;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Eumseong Bus Radar - offline WebView wrapper around assets/index.html.
 * All app data stays on-device (WebView localStorage).
 */
public class MainActivity extends Activity {
    private static final int REQ_FILE_CHOOSER = 1001;
    private static final int REQ_WRITE_STORAGE = 1002;
    private WebView webView;

    private static final int REQ_NOTIFICATION = 2002;
    private static final int REQ_LOCATION = 2001;
    private static final String ALARM_CHANNEL = "bus_alarm";

    private boolean notificationOk() {
        if (Build.VERSION.SDK_INT < 33) return true;
        return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean locationOk() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Minta izin notifikasi (Android 13+); dipanggil panduan & saat alarm dipasang. */
    void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !notificationOk()) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQ_NOTIFICATION);
        }
    }

    /**
     * Panduan izin optimal (v3.24, lanjutan v3.23): mencakup SEMUA izin
     * yang perlu tindakan pengguna dan benar dipakai fitur — alarm exact
     * + baterai (widget per menit, terutama vivo), notifikasi (alarm bus),
     * lokasi (GPS peta). Izin normal (internet, jaringan, wake lock,
     * getar, boot) otomatis dari sistem, tidak perlu panduan. Tombol
     * membuka tindakan untuk izin yang belum beres; sisanya muncul lagi
     * pada pembukaan berikutnya. "Nanti" menunda 7 hari.
     */
    private void maybeShowWidgetPermissionGuide() {
        boolean hasWidgets = WidgetRefreshScheduler.needsRefresh(this);
        boolean exactOk = !hasWidgets || WidgetRefreshScheduler.exactAlarmAllowed(this);
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        boolean batteryOk = !hasWidgets || pm == null
                || pm.isIgnoringBatteryOptimizations(getPackageName());
        boolean notifOk = notificationOk();
        boolean locOk = locationOk();
        if (exactOk && batteryOk && notifOk && locOk) return;
        SharedPreferences prefs = getSharedPreferences("widget_guide", Context.MODE_PRIVATE);
        if (System.currentTimeMillis() < prefs.getLong("snoozeUntil", 0L)) return;
        StringBuilder msg = new StringBuilder(
                "Agar bus radar bekerja optimal, izin berikut belum beres:\n");
        int n = 0;
        if (!exactOk) msg.append("\n").append(++n)
                .append(". Alarm & pengingat: izinkan, agar widget berganti tiap menit.");
        if (!batteryOk) msg.append("\n").append(++n)
                .append(". Baterai: pilih \"Tidak dibatasi\" / izinkan latar belakang, agar widget tidak ditunda HP.");
        if (!notifOk) msg.append("\n").append(++n)
                .append(". Notifikasi: izinkan, agar alarm bus muncul sebagai notifikasi.");
        if (!locOk) msg.append("\n").append(++n)
                .append(". Lokasi: izinkan, agar GPS peta menemukan halte/simpul terdekat.");
        msg.append("\n\nIzin lain (internet cuaca, cek jaringan, getar alarm, "
                + "hidup sesudah restart) otomatis dari sistem. "
                + "Widget menampilkan jam update terakhir (\u21bb) sebagai bukti.");
        // Kumpulkan tindakan yang belum beres; dialog Android maks 3 tombol
        // (2 tindakan + Nanti), sisanya ditawarkan pembukaan berikutnya.
        java.util.List<String[]> actions = new java.util.ArrayList<String[]>();
        if (!exactOk) actions.add(new String[]{"Buka izin alarm", "alarm"});
        if (!batteryOk) actions.add(new String[]{"Buka pengaturan baterai", "battery"});
        if (!notifOk) actions.add(new String[]{"Izinkan notifikasi", "notif"});
        if (!locOk) actions.add(new String[]{"Izinkan lokasi", "location"});
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Izin agar optimal")
                .setMessage(msg.toString())
                .setNegativeButton("Nanti", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs.edit().putLong("snoozeUntil",
                                System.currentTimeMillis() + 7L * 24 * 3600_000L).apply();
                    }
                });
        if (actions.size() > 0) {
            final String kind = actions.get(0)[1];
            b.setPositiveButton(actions.get(0)[0], new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    openPermissionAction(kind);
                }
            });
        }
        if (actions.size() > 1) {
            final String kind = actions.get(1)[1];
            b.setNeutralButton(actions.get(1)[0], new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    openPermissionAction(kind);
                }
            });
        }
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(new Runnable() {
                    @Override public void run() { if (!isFinishing()) b.show(); }
                }, 2500);
    }

    /**
     * Penjelasan layar kunci sekali tampil (v3.26): kit layar kunci vivo
     * hanya kit bawaan, jadi bus berikutnya tampil sebagai notifikasi
     * persisten yang hidup di layar kunci. Pengguna bisa mematikannya di
     * sini atau dari tombol Matikan pada notifikasinya.
     */
    private void maybeShowLockScreenGuide() {
        SharedPreferences prefs = getSharedPreferences("widget_guide", Context.MODE_PRIVATE);
        if (prefs.getBoolean("lockGuideShown", false)) return;
        prefs.edit().putBoolean("lockGuideShown", true).apply();
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Bus di layar kunci")
                .setMessage("Kit layar kunci vivo hanya menampilkan kit bawaan vivo, "
                        + "jadi widget bus tidak bisa masuk daftar \u201cTambah kit\u201d. "
                        + "Sebagai gantinya bus berikutnya kini tampil sebagai notifikasi "
                        + "persisten di layar kunci: nomor bus, jam berangkat, jam tiba, "
                        + "dan hitung mundur, berganti sendiri tiap menit.\n\n"
                        + "Pastikan notifikasi aplikasi diizinkan dan di pengaturan HP "
                        + "notifikasi layar kunci ditampilkan. Matikan kapan saja dari "
                        + "tombol Matikan pada notifikasinya.")
                .setPositiveButton("Oke, nyalakan", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        LockScreenNotifier.setEnabled(MainActivity.this, true);
                        requestNotificationPermission();
                    }
                })
                .setNegativeButton("Matikan", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        LockScreenNotifier.setEnabled(MainActivity.this, false);
                    }
                });
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(new Runnable() {
                    @Override public void run() { if (!isFinishing()) b.show(); }
                }, 1200);
    }

    private void openPermissionAction(String kind) {
        try {
            if ("alarm".equals(kind)) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            } else if ("battery".equals(kind)) {
                try {
                    startActivity(new Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:" + getPackageName())));
                } catch (Exception ignored) {
                    startActivity(new Intent(
                            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                }
            } else if ("notif".equals(kind)) {
                if (Build.VERSION.SDK_INT >= 33
                        && shouldShowRequestPermissionRationale(
                                Manifest.permission.POST_NOTIFICATIONS)) {
                    requestNotificationPermission();
                } else if (Build.VERSION.SDK_INT >= 33 && !notificationOk()
                        && getSharedPreferences("widget_guide", Context.MODE_PRIVATE)
                                .getBoolean("notifAsked", false)) {
                    // Sudah pernah diminta & ditolak permanen: ke pengaturan.
                    Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                    i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                    startActivity(i);
                } else {
                    getSharedPreferences("widget_guide", Context.MODE_PRIVATE)
                            .edit().putBoolean("notifAsked", true).apply();
                    requestNotificationPermission();
                }
            } else if ("location".equals(kind)) {
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
            }
        } catch (Exception ignored) {}
    }

    /** Notifikasi native alarm bus (v3.24): jalur WebView tidak punya Notification API. */
    void showAlarmNotification(String message) {
        try {
            NotificationManager nm = (NotificationManager)
                    getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26
                    && nm.getNotificationChannel(ALARM_CHANNEL) == null) {
                NotificationChannel ch = new NotificationChannel(ALARM_CHANNEL,
                        "Alarm bus", NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription("Pengingat bus yang akan berangkat");
                ch.enableVibration(true);
                nm.createNotificationChannel(ch);
            }
            Intent open = new Intent(this, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(this, ALARM_CHANNEL)
                    : new Notification.Builder(this);
            nb.setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("Eumseong Bus Radar")
                    .setContentText(message == null ? "" : message)
                    .setStyle(new Notification.BigTextStyle()
                            .bigText(message == null ? "" : message))
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .setVibrate(new long[]{0, 200, 100, 200});
            nm.notify(7001, nb.build());
        } catch (Exception ignored) {}
    }

    private ValueCallback<Uri[]> filePathCallback;
    private String pendingFileName;
    private String pendingMime;
    private byte[] pendingBytes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Widget dihitung ulang native dan alarm per menitnya dipastikan
        // hidup setiap aplikasi dibuka (v3.19).
        WidgetDataRefresher.refresh(this);
        WidgetRefreshScheduler.schedule(this);
        maybeShowWidgetPermissionGuide();
        maybeShowLockScreenGuide();

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#0C141D"));
        setContentView(webView);
        enterFullscreen();

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setUserAgentString(settings.getUserAgentString() + " EumseongBusRadarApp/3.15");
        settings.setGeolocationEnabled(true);
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 2001);
        }
        enterFullscreen();

        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                enterFullscreen();
                dispatchOpenTarget(getIntent());
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(intent, "Pilih foto voucher"),
                            REQ_FILE_CHOOSER);
                } catch (ActivityNotFoundException e) {
                    filePathCallback = null;
                    toast("Tidak ada aplikasi galeri/file di perangkat ini");
                    return false;
                }
                return true;
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog,
                                          boolean isUserGesture, Message resultMsg) {
                // target="_blank" links (Google Maps, Navitime, ...) open in the
                // user's real browser / maps app instead of a blank WebView window.
                WebView.HitTestResult hit = view.getHitTestResult();
                String url = hit != null ? hit.getExtra() : null;
                if (url != null) {
                    openExternal(url);
                    return false;
                }
                WebView transport = new WebView(MainActivity.this);
                transport.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        openExternal(req.getUrl().toString());
                        return true;
                    }
                });
                WebView.WebViewTransport t = (WebView.WebViewTransport) resultMsg.obj;
                t.setWebView(transport);
                resultMsg.sendToTarget();
                return true;
            }
        });

        applyBarColors(false);
        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        dispatchOpenTarget(intent);
    }

    private void dispatchOpenTarget(Intent intent) {
        if (webView == null || intent == null) return;
        String target = intent.getStringExtra("openTarget");
        if (target == null || target.isEmpty()) return;
        String safe = target.replaceAll("[^a-zA-Z0-9_-]", "");
        webView.evaluateJavascript(
                "window.handleBusOpenTarget&&window.handleBusOpenTarget('" + safe + "')", null);
    }

    private boolean handleUrl(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if ("file".equals(scheme) || "data".equals(scheme) || "blob".equals(scheme)
                || "about".equals(scheme)) {
            return false; // app itself
        }
        openExternal(uri.toString());
        return true;
    }

    private void openExternal(final String url) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent intent;
                    if (url.startsWith("intent:")) {
                        intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    }
                    intent.addCategory(Intent.CATEGORY_BROWSABLE);
                    startActivity(intent);
                } catch (Exception e) {
                    toast("Tidak bisa membuka tautan: " + url);
                }
            }
        });
    }

    private void applyBarColors(boolean dark) {
        Window window = getWindow();
        int bg = Color.parseColor("#0C141D");
        window.setStatusBarColor(bg);
        window.setNavigationBarColor(bg);
        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(flags);
        enterFullscreen();
        if (webView != null) webView.setBackgroundColor(bg);
    }

    private void toast(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Save an exported file (backup JSON / calendar .ics) into Downloads. */
    private void saveToDownloads(String name, String mime, byte[] bytes) {
        String safeName = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safeName.isEmpty()) safeName = "eumseong-bus-export";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                values.put(MediaStore.Downloads.MIME_TYPE, mime);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("MediaStore insert gagal");
                OutputStream out = getContentResolver().openOutputStream(uri);
                if (out == null) throw new IllegalStateException("OutputStream kosong");
                out.write(bytes);
                out.close();
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);
            } else {
                if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    pendingFileName = safeName;
                    pendingMime = mime;
                    pendingBytes = bytes;
                    requestPermissions(
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            REQ_WRITE_STORAGE);
                    return;
                }
                File dir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, safeName);
                FileOutputStream out = new FileOutputStream(file);
                out.write(bytes);
                out.close();
            }
            toast("Tersimpan di folder Download: " + safeName);
        } catch (Exception e) {
            toast("Gagal menyimpan file: " + e.getMessage());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_WRITE_STORAGE && pendingBytes != null) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveToDownloads(pendingFileName, pendingMime, pendingBytes);
            } else {
                toast("Izin penyimpanan ditolak; file tidak disimpan");
            }
            pendingFileName = null;
            pendingMime = null;
            pendingBytes = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE_CHOOSER && filePathCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        webView.evaluateJavascript(
                "(window.__androidBack && window.__androidBack()) ? 'handled' : 'exit'",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        if (value == null || !value.contains("handled")) {
                            finish();
                        }
                    }
                });
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    /** JavaScript bridge used by index.html when running inside the APK. */
    public class Bridge {
        @JavascriptInterface
        public void copyText(String text) {
            final String value = text == null ? "" : text;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ClipboardManager cm = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Eumseong Bus Radar", value));
                    }
                }
            });
        }

        @JavascriptInterface
        public void openExternal(String url) {
            if (url != null) MainActivity.this.openExternal(url);
        }

        @JavascriptInterface
        public void saveFile(String name, String mime, String base64) {
            try {
                byte[] bytes = Base64.decode(base64 == null ? "" : base64, Base64.DEFAULT);
                saveToDownloads(name == null ? "export" : name,
                        mime == null ? "application/octet-stream" : mime, bytes);
            } catch (Exception e) {
                toast("Gagal menyimpan file: " + e.getMessage());
            }
        }

        /**
         * Teruskan data bus berikutnya ke semua varian widget.
         * Payload JSON dari JS memuat nomor bus, rute, jam berangkat
         * asal, jam tiba acuan, dan tiga bus berikutnya.
         */
        @JavascriptInterface
        public void updateWidgetData(String json) {
            try {
                JSONObject data = new JSONObject(json == null ? "{}" : json);
                StringBuilder upcoming = new StringBuilder();
                JSONArray rows = data.optJSONArray("upcoming");
                if (rows != null) {
                    for (int i = 0; i < Math.min(3, rows.length()); i++) {
                        JSONObject row = rows.optJSONObject(i);
                        if (row == null) continue;
                        if (upcoming.length() > 0) upcoming.append("\n\n");
                        upcoming.append(BusWidgetProviderBase.shortRouteLine(
                                row.optString("busNo", ""),
                                row.optString("route", "Bus berikutnya"), true))
                                .append('\n')
                                .append(row.optString("departLabel", "Berangkat asal"))
                                .append(' ').append(row.optString("departTime", "--:--"))
                                .append(" · ")
                                .append(row.optString("arriveLabel", "Tiba acuan"))
                                .append(' ').append(row.optString("arriveTime", "±--:--"));
                    }
                }
                SharedPreferences prefs = getSharedPreferences(
                        BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor
                        .putBoolean(BusWidgetProviderBase.KEY_HAS_DATA,
                                data.optBoolean("hasData", true))
                        .putBoolean(BusWidgetProviderBase.KEY_EMPTY,
                                data.optBoolean("empty", false))
                        .putString(BusWidgetProviderBase.KEY_MODE,
                                data.optString("mode", "origin"))
                        .putString(BusWidgetProviderBase.KEY_ROUTE,
                                data.optString("route", ""))
                        .putString(BusWidgetProviderBase.KEY_BUS_NO,
                                data.optString("busNo", ""))
                        .putString(BusWidgetProviderBase.KEY_ORIGIN_NAME,
                                data.optString("originName", ""))
                        .putString(BusWidgetProviderBase.KEY_ANCHOR_NAME,
                                data.optString("anchorName", ""))
                        .putString(BusWidgetProviderBase.KEY_DEPART_LABEL,
                                data.optString("departLabel", "Berangkat asal"))
                        .putString(BusWidgetProviderBase.KEY_DEPART_TIME,
                                data.optString("departTime", "--:--"))
                        .putString(BusWidgetProviderBase.KEY_ARRIVE_LABEL,
                                data.optString("arriveLabel", "Tiba acuan"))
                        .putString(BusWidgetProviderBase.KEY_ARRIVE_TIME,
                                data.optString("arriveTime", "±--:--"))
                        .putString(BusWidgetProviderBase.KEY_PRIMARY_LABEL,
                                data.optString("primaryLabel", "Berangkat asal"))
                        .putString(BusWidgetProviderBase.KEY_PRIMARY_TIME,
                                data.optString("primaryTime", "--:--"))
                        .putString(BusWidgetProviderBase.KEY_SECONDARY_LABEL,
                                data.optString("secondaryLabel", "Tiba acuan"))
                        .putString(BusWidgetProviderBase.KEY_SECONDARY_TIME,
                                data.optString("secondaryTime", "±--:--"))
                        .putLong(BusWidgetProviderBase.KEY_COUNTDOWN_AT,
                                data.optLong("countdownAt", 0L))
                        .putString(BusWidgetProviderBase.KEY_ALARM,
                                data.optString("alarmText", ""))
                        .putString(BusWidgetProviderBase.KEY_UPCOMING,
                                upcoming.toString())
                        .putLong(BusWidgetProviderBase.KEY_UPDATED_AT,
                                data.optLong("updatedAt", System.currentTimeMillis()));
                JSONObject config = data.optJSONObject("config");
                if (config != null) {
                    editor.putString(WidgetDataRefresher.KEY_CONFIG_CORRIDOR_DIR,
                                    config.optString("corridorDir", "ALL"))
                            .putString(WidgetDataRefresher.KEY_CONFIG_ANCHOR,
                                    config.optString("countdownAnchor", "SEONGBON"))
                            .putBoolean(WidgetDataRefresher.KEY_CONFIG_PEAK,
                                    config.optBoolean("peakDelayAdvisor", true))
                            .putInt(WidgetDataRefresher.KEY_CONFIG_LEAD,
                                    config.optInt("leadMinutes", 10))
                            .putString(WidgetDataRefresher.KEY_CONFIG_CUSTOM,
                                    config.optJSONArray("customSchedules") != null
                                            ? config.optJSONArray("customSchedules").toString() : "[]")
                            .putString(WidgetDataRefresher.KEY_CONFIG_ALARMS,
                                    config.optJSONObject("alarms") != null
                                            ? config.optJSONObject("alarms").toString() : "{}");
                }
                editor.apply();
                BusWidgetProviderBase.updateAll(MainActivity.this);
                WidgetRefreshScheduler.schedule(MainActivity.this);
            } catch (Exception ignored) {
                // Payload widget rusak tidak boleh mengganggu aplikasi utama.
            }
        }

        /** Kompatibilitas jembatan lama; data baru memakai updateWidgetData. */
        @JavascriptInterface
        public void updateWidget(String route, String busNo, String timeText,
                                 long departAtMillis, String alarmText) {
            try {
                JSONObject data = new JSONObject();
                data.put("hasData", true);
                data.put("route", route == null ? "" : route);
                data.put("busNo", busNo == null ? "" : busNo);
                data.put("departLabel", "Berangkat asal");
                data.put("departTime", timeText == null ? "--:--" : timeText);
                data.put("arriveLabel", "Tiba acuan");
                data.put("arriveTime", "±--:--");
                data.put("primaryLabel", "Berangkat asal");
                data.put("primaryTime", timeText == null ? "--:--" : timeText);
                data.put("secondaryLabel", "Tiba acuan");
                data.put("secondaryTime", "±--:--");
                data.put("countdownAt", departAtMillis);
                data.put("alarmText", alarmText == null ? "" : alarmText);
                updateWidgetData(data.toString());
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public void notifyAlarm(final String message) {
            runOnUiThread(new Runnable() {
                @Override public void run() { showAlarmNotification(message); }
            });
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    MainActivity.this.requestNotificationPermission();
                }
            });
        }

        @JavascriptInterface
        public void setLockScreenNotification(final boolean on) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    LockScreenNotifier.setEnabled(MainActivity.this, on);
                    if (on) requestNotificationPermission();
                }
            });
        }

        @JavascriptInterface
        public boolean isLockScreenNotificationOn() {
            return LockScreenNotifier.enabled(MainActivity.this);
        }

        @JavascriptInterface
        public void setDarkMode(final boolean dark) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    applyBarColors(dark);
                }
            });
        }
    }

    private void enterFullscreen() {
        // Fullscreen immersive seperti Teman Saenghwal: status bar dan
        // navigation bar tersembunyi, konten sampai tepi layar. Geser
        // dari tepi menampilkan bar sementara lalu sembunyi lagi.
        try {
            Window window = getWindow();
            int theme = Color.parseColor("#0C141D");
            window.setStatusBarColor(theme);
            window.setNavigationBarColor(theme);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(lp);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.hide(WindowInsets.Type.statusBars()
                            | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    controller.setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
                }
            }
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onResume() {
        super.onResume();
        enterFullscreen();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        enterFullscreen();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterFullscreen();
    }
}
