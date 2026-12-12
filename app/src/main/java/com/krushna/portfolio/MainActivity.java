package com.krushna.portfolio;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {

    private static final String PORTFOLIO_URL = "https://krishnagujar592-cell.github.io/krushna-gujar-patil/";
    private static final String APK_DOWNLOAD_URL = "https://github.com/krishnagujar592-cell/krushna-portfolio-app/releases/download/v1.0/Krushna-Portfolio-v1.0.apk";
    private static final String SITE_HOST = "krishnagujar592-cell.github.io";

    private static final String PREFS_NAME = "krushna_app_prefs";
    private static final String KEY_ZOOM_PCT = "zoom_pct";
    private static final String KEY_LIQUID_GLASS = "liquid_glass";
    private static final String KEY_COMPACT_HEADER = "compact_header";
    private static final String KEY_HUD_HIDDEN = "hud_hidden";

    private static final int MIN_ZOOM_PCT = 65;
    private static final int MAX_ZOOM_PCT = 120;

    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View splashOverlay;
    private View offlineOverlay;

    private LinearLayout topGlassBar;
    private LinearLayout bottomGlassBar;
    private TextView restoreBarsPill;
    private TextView screenSizeBtn;
    private TextView glassBadgeBtn;

    private View displaySheetOverlay;
    private TextView zoomPctValue;
    private SeekBar zoomSeekBar;
    private TextView presetMiniBtn;
    private TextView presetSmallBtn;
    private TextView presetNormalBtn;
    private TextView presetLargeBtn;
    private SwitchCompat switchLiquidGlass;
    private SwitchCompat switchCompactBar;

    private TextView[] navTabs;

    private SharedPreferences prefs;
    private int zoomPct = 90;
    private boolean liquidGlassEnabled = true;
    private boolean compactWebHeader = false;
    private boolean hudHidden = false;

    private boolean firstLoadComplete = false;
    private boolean hadMainFrameError = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        zoomPct = clampZoom(prefs.getInt(KEY_ZOOM_PCT, 90));
        liquidGlassEnabled = prefs.getBoolean(KEY_LIQUID_GLASS, true);
        compactWebHeader = prefs.getBoolean(KEY_COMPACT_HEADER, false);
        hudHidden = prefs.getBoolean(KEY_HUD_HIDDEN, false);

        bindViews();
        configureWebView();
        configureSwipeRefresh();
        configureControls();
        configureBackPress();
        syncUiState();

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
            splashOverlay.setVisibility(View.GONE);
            firstLoadComplete = true;
        } else {
            webView.loadUrl(PORTFOLIO_URL);
        }
    }

    private void bindViews() {
        webView = findViewById(R.id.webView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        splashOverlay = findViewById(R.id.splashOverlay);
        offlineOverlay = findViewById(R.id.offlineOverlay);

        topGlassBar = findViewById(R.id.topGlassBar);
        bottomGlassBar = findViewById(R.id.bottomGlassBar);
        restoreBarsPill = findViewById(R.id.restoreBarsPill);
        screenSizeBtn = findViewById(R.id.screenSizeBtn);
        glassBadgeBtn = findViewById(R.id.glassBadgeBtn);

        displaySheetOverlay = findViewById(R.id.displaySheetOverlay);
        zoomPctValue = findViewById(R.id.zoomPctValue);
        zoomSeekBar = findViewById(R.id.zoomSeekBar);
        presetMiniBtn = findViewById(R.id.presetMiniBtn);
        presetSmallBtn = findViewById(R.id.presetSmallBtn);
        presetNormalBtn = findViewById(R.id.presetNormalBtn);
        presetLargeBtn = findViewById(R.id.presetLargeBtn);
        switchLiquidGlass = findViewById(R.id.switchLiquidGlass);
        switchCompactBar = findViewById(R.id.switchCompactBar);

        navTabs = new TextView[] {
            findViewById(R.id.navTabHome),
            findViewById(R.id.navTabApps),
            findViewById(R.id.navTabProjects),
            findViewById(R.id.navTabSaved),
            findViewById(R.id.navTabContact)
        };
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUri(request.getUrl());
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                hadMainFrameError = false;
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                if (!hadMainFrameError) {
                    offlineOverlay.setVisibility(View.GONE);
                    applyWebUiEnhancements();
                }
                if (!firstLoadComplete) {
                    firstLoadComplete = true;
                    splashOverlay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    hadMainFrameError = true;
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    splashOverlay.setVisibility(View.GONE);
                    offlineOverlay.setVisibility(View.VISIBLE);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView tempWebView = new WebView(MainActivity.this);
                tempWebView.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        Uri url = request.getUrl();
                        if (!handleUri(url)) {
                            webView.loadUrl(url.toString());
                        }
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(tempWebView);
                resultMsg.sendToTarget();
                return true;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
                if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                    openExternalUri(Uri.parse(url));
                } else {
                    Toast.makeText(MainActivity.this, "Opening download...", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void configureControls() {
        Button retryBtn = findViewById(R.id.retryBtn);
        retryBtn.setOnClickListener(v -> {
            offlineOverlay.setVisibility(View.GONE);
            hadMainFrameError = false;
            webView.loadUrl(PORTFOLIO_URL);
        });

        screenSizeBtn.setOnClickListener(v -> displaySheetOverlay.setVisibility(View.VISIBLE));

        glassBadgeBtn.setOnClickListener(v -> {
            liquidGlassEnabled = !liquidGlassEnabled;
            prefs.edit().putBoolean(KEY_LIQUID_GLASS, liquidGlassEnabled).apply();
            syncUiState();
            applyWebUiEnhancements();
            Toast.makeText(this, liquidGlassEnabled ? "iOS Liquid Glass UI ON" : "Classic UI ON", Toast.LENGTH_SHORT).show();
        });

        TextView shareAppBtn = findViewById(R.id.shareAppBtn);
        shareAppBtn.setOnClickListener(v -> sharePortfolio());

        TextView hideBarsBtn = findViewById(R.id.hideBarsBtn);
        hideBarsBtn.setOnClickListener(v -> {
            hudHidden = true;
            prefs.edit().putBoolean(KEY_HUD_HIDDEN, true).apply();
            syncUiState();
            applyWebUiEnhancements();
        });

        restoreBarsPill.setOnClickListener(v -> {
            hudHidden = false;
            prefs.edit().putBoolean(KEY_HUD_HIDDEN, false).apply();
            syncUiState();
            applyWebUiEnhancements();
        });

        displaySheetOverlay.setOnClickListener(v -> displaySheetOverlay.setVisibility(View.GONE));
        findViewById(R.id.displaySheet).setOnClickListener(v -> { /* consume inside taps */ });
        findViewById(R.id.closeSheetBtn).setOnClickListener(v -> displaySheetOverlay.setVisibility(View.GONE));

        zoomSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    updateZoom(MIN_ZOOM_PCT + progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        presetMiniBtn.setOnClickListener(v -> updateZoom(70));
        presetSmallBtn.setOnClickListener(v -> updateZoom(85));
        presetNormalBtn.setOnClickListener(v -> updateZoom(100));
        presetLargeBtn.setOnClickListener(v -> updateZoom(115));

        switchLiquidGlass.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (liquidGlassEnabled != isChecked) {
                liquidGlassEnabled = isChecked;
                prefs.edit().putBoolean(KEY_LIQUID_GLASS, liquidGlassEnabled).apply();
                syncUiState();
                applyWebUiEnhancements();
            }
        });

        switchCompactBar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (compactWebHeader != isChecked) {
                compactWebHeader = isChecked;
                prefs.edit().putBoolean(KEY_COMPACT_HEADER, compactWebHeader).apply();
                applyWebUiEnhancements();
            }
        });

        wireBottomNav(0, null);
        wireBottomNav(1, "download-app");
        wireBottomNav(2, "projects");
        wireBottomNav(3, "my-workspace");
        wireBottomNav(4, "contact");
    }

    private void wireBottomNav(int index, String sectionId) {
        navTabs[index].setOnClickListener(v -> {
            setActiveTab(index);
            if (sectionId == null) {
                webView.evaluateJavascript("window.scrollTo({ top: 0, behavior: 'smooth' });", null);
            } else {
                String js = "var el = document.getElementById('" + sectionId + "'); if (el) { el.scrollIntoView({ behavior: 'smooth' }); }";
                webView.evaluateJavascript(js, null);
            }
        });
    }

    private void setActiveTab(int activeIdx) {
        int accent = ContextCompat.getColor(this, R.color.wc_accent);
        int text = ContextCompat.getColor(this, R.color.wc_text);
        for (int i = 0; i < navTabs.length; i++) {
            boolean active = (i == activeIdx);
            navTabs[i].setBackgroundResource(active ? R.drawable.liquid_glass_chip_active : R.drawable.liquid_glass_chip_idle);
            navTabs[i].setTextColor(active ? accent : text);
        }
    }

    private void updateZoom(int newPct) {
        zoomPct = clampZoom(newPct);
        prefs.edit().putInt(KEY_ZOOM_PCT, zoomPct).apply();
        syncUiState();
        applyWebUiEnhancements();
    }

    private int clampZoom(int pct) {
        return Math.max(MIN_ZOOM_PCT, Math.min(MAX_ZOOM_PCT, pct));
    }

    private void syncUiState() {
        screenSizeBtn.setText("Aa " + zoomPct + "%");
        zoomPctValue.setText(zoomPct + "%");
        zoomSeekBar.setProgress(zoomPct - MIN_ZOOM_PCT);

        glassBadgeBtn.setText(liquidGlassEnabled ? "Glass ON" : "Glass OFF");
        glassBadgeBtn.setBackgroundResource(liquidGlassEnabled ? R.drawable.liquid_glass_chip_active : R.drawable.liquid_glass_chip_idle);
        glassBadgeBtn.setTextColor(ContextCompat.getColor(this, liquidGlassEnabled ? R.color.wc_accent : R.color.wc_muted));

        if (switchLiquidGlass.isChecked() != liquidGlassEnabled) {
            switchLiquidGlass.setChecked(liquidGlassEnabled);
        }
        if (switchCompactBar.isChecked() != compactWebHeader) {
            switchCompactBar.setChecked(compactWebHeader);
        }

        updatePresetChip(presetMiniBtn, zoomPct <= 75);
        updatePresetChip(presetSmallBtn, zoomPct > 75 && zoomPct <= 92);
        updatePresetChip(presetNormalBtn, zoomPct > 92 && zoomPct <= 107);
        updatePresetChip(presetLargeBtn, zoomPct > 107);

        topGlassBar.setVisibility(hudHidden ? View.GONE : View.VISIBLE);
        bottomGlassBar.setVisibility(hudHidden ? View.GONE : View.VISIBLE);
        restoreBarsPill.setVisibility(hudHidden ? View.VISIBLE : View.GONE);
    }

    private void updatePresetChip(TextView chip, boolean active) {
        chip.setBackgroundResource(active ? R.drawable.liquid_glass_chip_active : R.drawable.liquid_glass_chip_idle);
        chip.setTextColor(ContextCompat.getColor(this, active ? R.color.wc_accent : R.color.wc_text));
    }

    private void applyWebUiEnhancements() {
        if (webView == null) return;
        double ratio = zoomPct / 100.0;
        int topPad = hudHidden ? 0 : (int) Math.round(54.0 / ratio);
        int bottomPad = hudHidden ? 16 : (int) Math.round(78.0 / ratio);

        String glassCss = liquidGlassEnabled
            ? ".glass-card,.login-card,.modal-card,.security-strip,.apk-card,.faq-item{"
              + "backdrop-filter:blur(22px) saturate(185%) !important;"
              + "-webkit-backdrop-filter:blur(22px) saturate(185%) !important;"
              + "border:1px solid rgba(255,255,255,0.62) !important;"
              + "box-shadow:0 12px 30px rgba(30,21,16,0.10),inset 0 1px 0 rgba(255,255,255,0.78) !important;"
              + "border-radius:22px !important;}"
              + ".site-header,.login-tabs,.theme-select,.copy-chip,.social-pill,.btn{"
              + "backdrop-filter:blur(16px) saturate(165%) !important;"
              + "-webkit-backdrop-filter:blur(16px) saturate(165%) !important;"
              + "border-radius:18px !important;}"
              + ".btn{box-shadow:0 6px 16px rgba(30,21,16,0.08),inset 0 1px 0 rgba(255,255,255,0.45) !important;}"
              + ".login-tab.active{border-radius:14px !important;box-shadow:0 4px 12px rgba(122,73,46,0.25) !important;}"
            : "";

        String headerCss = compactWebHeader ? ".site-header{display:none !important;}" : "";

        String fullCss = "html{zoom:" + ratio + ";scroll-padding-top:" + topPad + "px;}"
            + "body{padding-top:" + topPad + "px !important;padding-bottom:" + bottomPad + "px !important;overflow-x:hidden;}"
            + ".login-gate{padding-top:" + Math.max(12, topPad) + "px !important;padding-bottom:" + bottomPad + "px !important;}"
            + glassCss
            + headerCss;

        String escapedCss = fullCss.replace("\\", "\\\\").replace("'", "\\'");
        String js = "(function(){"
            + "var id='kgp-app-ui-style';"
            + "var s=document.getElementById(id);"
            + "if(!s){s=document.createElement('style');s.id=id;document.head.appendChild(s);}"
            + "s.textContent='" + escapedCss + "';"
            + "})();";

        webView.evaluateJavascript(js, null);
    }

    private void sharePortfolio() {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Krushna Narayan Gujar Patil — App & Web Developer");
        sendIntent.putExtra(
            Intent.EXTRA_TEXT,
            "Check out Krushna Narayan Gujar Patil's Portfolio & Android App:\nWebsite: " + PORTFOLIO_URL + "\nAndroid APK: " + APK_DOWNLOAD_URL
        );
        startActivity(Intent.createChooser(sendIntent, "Share Krushna Portfolio"));
    }

    private void configureSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.wc_accent);
        swipeRefresh.setOnChildScrollUpCallback((parent, child) -> webView.getScrollY() > 0);
        swipeRefresh.setOnRefreshListener(() -> {
            hadMainFrameError = false;
            webView.reload();
        });
    }

    private void configureBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (displaySheetOverlay.getVisibility() == View.VISIBLE) {
                    displaySheetOverlay.setVisibility(View.GONE);
                } else if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private boolean handleUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
        String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";
        String path = uri.getPath() != null ? uri.getPath().toLowerCase() : "";

        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            openExternalUri(uri);
            return true;
        }

        if (path.endsWith(".apk")) {
            openExternalUri(uri);
            return true;
        }

        if (SITE_HOST.equals(host) || host.endsWith(".firebaseapp.com")) {
            return false;
        }

        openExternalUri(uri);
        return true;
    }

    private void openExternalUri(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app available to open this link.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }
}
