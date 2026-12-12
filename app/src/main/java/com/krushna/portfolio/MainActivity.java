package com.krushna.portfolio;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.view.WindowManager;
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
    private static final String KEY_DARK_HUD = "dark_hud";
    private static final String KEY_NIGHT_EYE = "night_eye";
    private static final String KEY_KEEP_AWAKE = "keep_awake";
    private static final String KEY_COMPACT_HEADER = "compact_header";
    private static final String KEY_HUD_HIDDEN = "hud_hidden";

    private static final int MIN_ZOOM_PCT = 65;
    private static final int MAX_ZOOM_PCT = 120;

    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View nightEyeOverlay;
    private View homeScreenOverlay;
    private View offlineOverlay;

    private LinearLayout homeHeroCard;
    private LinearLayout homeTileApps;
    private LinearLayout homeTileEstimate;
    private LinearLayout homeTileSaved;
    private LinearLayout homeTileProjects;
    private LinearLayout homeControlsCard;
    private LinearLayout homeSocialCard;
    private LinearLayout offlineCard;

    private TextView homeAvailableBadge;
    private TextView homeOwnerName;
    private TextView homeOwnerRole;
    private TextView homeHeroDesc;
    private TextView homeWaBtn;
    private TextView homeCallBtn;
    private TextView homeMailBtn;
    private TextView homeTileAppsTag, homeTileAppsTitle, homeTileAppsDesc;
    private TextView homeTileEstimateTag, homeTileEstimateTitle, homeTileEstimateDesc;
    private TextView homeTileSavedTag, homeTileSavedTitle, homeTileSavedDesc;
    private TextView homeTileProjectsTag, homeTileProjectsTitle, homeTileProjectsDesc;
    private TextView homeDisplayCardTitle, homeCustomizeBtn;
    private TextView homeScale75Btn, homeScale90Btn, homeNightToggleBtn, homeDarkGlassBtn;
    private TextView homeSocialTitle, homeGhBtn, homeIgBtn, homeFbBtn, homeSnapBtn;
    private TextView offlineTitleText, offlineDescText;

    private LinearLayout topGlassBar;
    private LinearLayout bottomGlassBar;
    private LinearLayout displaySheet;
    private TextView topBrandTitle;
    private TextView restoreBarsPill;
    private TextView screenSizeBtn;
    private TextView glassBadgeBtn;
    private TextView shareAppBtn;
    private TextView hideBarsBtn;

    private View displaySheetOverlay;
    private TextView sheetTitleText;
    private TextView screenSizeLabelText;
    private TextView netStatusBadge;
    private TextView copySiteLinkBtn;
    private TextView reloadPageBtn;
    private TextView zoomPctValue;
    private SeekBar zoomSeekBar;
    private TextView presetMiniBtn;
    private TextView presetSmallBtn;
    private TextView presetNormalBtn;
    private TextView presetLargeBtn;
    private TextView labelLiquidGlass;
    private TextView labelDarkHud;
    private TextView labelNightEye;
    private TextView labelKeepAwake;
    private TextView labelCompactHeader;
    private TextView quickContactTitle;
    private TextView quickWaBtn;
    private TextView quickCallBtn;
    private TextView quickMailBtn;
    private SwitchCompat switchLiquidGlass;
    private SwitchCompat switchDarkHud;
    private SwitchCompat switchNightEye;
    private SwitchCompat switchKeepAwake;
    private SwitchCompat switchCompactBar;

    private TextView[] navTabs;
    private int activeNavTabIndex = 0;

    private SharedPreferences prefs;
    private int zoomPct = 90;
    private boolean liquidGlassEnabled = true;
    private boolean darkHudEnabled = false;
    private boolean nightEyeEnabled = false;
    private boolean keepAwakeEnabled = false;
    private boolean compactWebHeader = false;
    private boolean hudHidden = false;
    private boolean showingHomeScreen = true;

    private boolean hadMainFrameError = false;
    private String pendingScrollSectionId = null;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadPreferences();

        bindViews();
        configureWebView();
        configureSwipeRefresh();
        configureHomeScreen();
        configureControls();
        configureBackPress();
        syncUiState();

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(PORTFOLIO_URL);
        }
    }

    private void loadPreferences() {
        zoomPct = clampZoom(prefs.getInt(KEY_ZOOM_PCT, 90));
        liquidGlassEnabled = prefs.getBoolean(KEY_LIQUID_GLASS, true);
        darkHudEnabled = prefs.getBoolean(KEY_DARK_HUD, false);
        nightEyeEnabled = prefs.getBoolean(KEY_NIGHT_EYE, false);
        keepAwakeEnabled = prefs.getBoolean(KEY_KEEP_AWAKE, false);
        compactWebHeader = prefs.getBoolean(KEY_COMPACT_HEADER, false);
        hudHidden = prefs.getBoolean(KEY_HUD_HIDDEN, false);
    }

    private void bindViews() {
        webView = findViewById(R.id.webView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        nightEyeOverlay = findViewById(R.id.nightEyeOverlay);
        homeScreenOverlay = findViewById(R.id.homeScreenOverlay);
        offlineOverlay = findViewById(R.id.offlineOverlay);

        homeHeroCard = findViewById(R.id.homeHeroCard);
        homeTileApps = findViewById(R.id.homeTileApps);
        homeTileEstimate = findViewById(R.id.homeTileEstimate);
        homeTileSaved = findViewById(R.id.homeTileSaved);
        homeTileProjects = findViewById(R.id.homeTileProjects);
        homeControlsCard = findViewById(R.id.homeControlsCard);
        homeSocialCard = findViewById(R.id.homeSocialCard);
        offlineCard = findViewById(R.id.offlineCard);

        homeAvailableBadge = findViewById(R.id.homeAvailableBadge);
        homeOwnerName = findViewById(R.id.homeOwnerName);
        homeOwnerRole = findViewById(R.id.homeOwnerRole);
        homeHeroDesc = findViewById(R.id.homeHeroDesc);
        homeWaBtn = findViewById(R.id.homeWaBtn);
        homeCallBtn = findViewById(R.id.homeCallBtn);
        homeMailBtn = findViewById(R.id.homeMailBtn);

        homeTileAppsTag = findViewById(R.id.homeTileAppsTag);
        homeTileAppsTitle = findViewById(R.id.homeTileAppsTitle);
        homeTileAppsDesc = findViewById(R.id.homeTileAppsDesc);
        homeTileEstimateTag = findViewById(R.id.homeTileEstimateTag);
        homeTileEstimateTitle = findViewById(R.id.homeTileEstimateTitle);
        homeTileEstimateDesc = findViewById(R.id.homeTileEstimateDesc);
        homeTileSavedTag = findViewById(R.id.homeTileSavedTag);
        homeTileSavedTitle = findViewById(R.id.homeTileSavedTitle);
        homeTileSavedDesc = findViewById(R.id.homeTileSavedDesc);
        homeTileProjectsTag = findViewById(R.id.homeTileProjectsTag);
        homeTileProjectsTitle = findViewById(R.id.homeTileProjectsTitle);
        homeTileProjectsDesc = findViewById(R.id.homeTileProjectsDesc);

        homeDisplayCardTitle = findViewById(R.id.homeDisplayCardTitle);
        homeCustomizeBtn = findViewById(R.id.homeCustomizeBtn);
        homeScale75Btn = findViewById(R.id.homeScale75Btn);
        homeScale90Btn = findViewById(R.id.homeScale90Btn);
        homeNightToggleBtn = findViewById(R.id.homeNightToggleBtn);
        homeDarkGlassBtn = findViewById(R.id.homeDarkGlassBtn);
        homeSocialTitle = findViewById(R.id.homeSocialTitle);
        homeGhBtn = findViewById(R.id.homeGhBtn);
        homeIgBtn = findViewById(R.id.homeIgBtn);
        homeFbBtn = findViewById(R.id.homeFbBtn);
        homeSnapBtn = findViewById(R.id.homeSnapBtn);
        offlineTitleText = findViewById(R.id.offlineTitleText);
        offlineDescText = findViewById(R.id.offlineDescText);

        topGlassBar = findViewById(R.id.topGlassBar);
        bottomGlassBar = findViewById(R.id.bottomGlassBar);
        displaySheet = findViewById(R.id.displaySheet);
        topBrandTitle = findViewById(R.id.topBrandTitle);
        restoreBarsPill = findViewById(R.id.restoreBarsPill);
        screenSizeBtn = findViewById(R.id.screenSizeBtn);
        glassBadgeBtn = findViewById(R.id.glassBadgeBtn);
        shareAppBtn = findViewById(R.id.shareAppBtn);
        hideBarsBtn = findViewById(R.id.hideBarsBtn);

        displaySheetOverlay = findViewById(R.id.displaySheetOverlay);
        sheetTitleText = findViewById(R.id.sheetTitleText);
        screenSizeLabelText = findViewById(R.id.screenSizeLabelText);
        netStatusBadge = findViewById(R.id.netStatusBadge);
        copySiteLinkBtn = findViewById(R.id.copySiteLinkBtn);
        reloadPageBtn = findViewById(R.id.reloadPageBtn);
        zoomPctValue = findViewById(R.id.zoomPctValue);
        zoomSeekBar = findViewById(R.id.zoomSeekBar);
        presetMiniBtn = findViewById(R.id.presetMiniBtn);
        presetSmallBtn = findViewById(R.id.presetSmallBtn);
        presetNormalBtn = findViewById(R.id.presetNormalBtn);
        presetLargeBtn = findViewById(R.id.presetLargeBtn);
        labelLiquidGlass = findViewById(R.id.labelLiquidGlass);
        labelDarkHud = findViewById(R.id.labelDarkHud);
        labelNightEye = findViewById(R.id.labelNightEye);
        labelKeepAwake = findViewById(R.id.labelKeepAwake);
        labelCompactHeader = findViewById(R.id.labelCompactHeader);
        quickContactTitle = findViewById(R.id.quickContactTitle);
        quickWaBtn = findViewById(R.id.quickWaBtn);
        quickCallBtn = findViewById(R.id.quickCallBtn);
        quickMailBtn = findViewById(R.id.quickMailBtn);
        switchLiquidGlass = findViewById(R.id.switchLiquidGlass);
        switchDarkHud = findViewById(R.id.switchDarkHud);
        switchNightEye = findViewById(R.id.switchNightEye);
        switchKeepAwake = findViewById(R.id.switchKeepAwake);
        switchCompactBar = findViewById(R.id.switchCompactBar);

        navTabs = new TextView[] {
            findViewById(R.id.navTabHome),
            findViewById(R.id.navTabSite),
            findViewById(R.id.navTabApps),
            findViewById(R.id.navTabSaved),
            findViewById(R.id.navTabContact)
        };
    }

    private void configureHomeScreen() {
        findViewById(R.id.homeOpenSiteBtn).setOnClickListener(v -> openWebsiteSection(1, null));
        homeWaBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://wa.me/919673911067")));
        homeCallBtn.setOnClickListener(v -> openExternalUri(Uri.parse("tel:+919373531067")));
        homeMailBtn.setOnClickListener(v -> openExternalUri(Uri.parse("mailto:krushnagujar55@gmail.com")));

        homeTileApps.setOnClickListener(v -> openWebsiteSection(2, "download-app"));
        homeTileEstimate.setOnClickListener(v -> openWebsiteSection(3, "estimator"));
        homeTileSaved.setOnClickListener(v -> openWebsiteSection(1, "my-workspace"));
        homeTileProjects.setOnClickListener(v -> openWebsiteSection(1, "projects"));

        homeCustomizeBtn.setOnClickListener(v -> {
            updateNetworkBadge();
            displaySheetOverlay.setVisibility(View.VISIBLE);
        });
        homeScale75Btn.setOnClickListener(v -> updateZoom(75));
        homeScale90Btn.setOnClickListener(v -> updateZoom(90));
        homeNightToggleBtn.setOnClickListener(v -> {
            nightEyeEnabled = !nightEyeEnabled;
            prefs.edit().putBoolean(KEY_NIGHT_EYE, nightEyeEnabled).apply();
            syncUiState();
        });
        homeDarkGlassBtn.setOnClickListener(v -> {
            darkHudEnabled = !darkHudEnabled;
            prefs.edit().putBoolean(KEY_DARK_HUD, darkHudEnabled).apply();
            syncUiState();
        });

        homeGhBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://github.com/krishnagujar592-cell")));
        homeIgBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://www.instagram.com/krushnagujarpatil_o5?jplx=MWN3bjFha2l6aTVkNw==")));
        homeFbBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://www.facebook.com/share/1EcoM761Yo/")));
        homeSnapBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://www.snapchat.com/add/krushna_o55?share_id=deBuYZGEm5U&locale=en-MM")));
    }

    private void showHomeScreen() {
        showingHomeScreen = true;
        activeNavTabIndex = 0;
        homeScreenOverlay.setVisibility(View.VISIBLE);
        offlineOverlay.setVisibility(View.GONE);
        syncNavTabs();
    }

    private void openWebsiteSection(int tabIndex, String sectionId) {
        showingHomeScreen = false;
        activeNavTabIndex = tabIndex;
        homeScreenOverlay.setVisibility(View.GONE);
        syncNavTabs();

        if (hadMainFrameError) {
            offlineOverlay.setVisibility(View.VISIBLE);
            pendingScrollSectionId = sectionId;
            return;
        }
        offlineOverlay.setVisibility(View.GONE);
        if (sectionId == null) {
            webView.evaluateJavascript("window.scrollTo({ top: 0, behavior: 'smooth' });", null);
        } else {
            scrollToWebSection(sectionId);
        }
    }

    private void scrollToWebSection(String sectionId) {
        String js = "var el = document.getElementById('" + sectionId + "'); if (el) { el.scrollIntoView({ behavior: 'smooth' }); }";
        webView.evaluateJavascript(js, null);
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
                if (!showingHomeScreen) {
                    progressBar.setVisibility(View.VISIBLE);
                }
                updateNetworkBadge();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                updateNetworkBadge();
                if (!hadMainFrameError) {
                    offlineOverlay.setVisibility(View.GONE);
                    applyWebUiEnhancements();
                    if (!showingHomeScreen && pendingScrollSectionId != null) {
                        scrollToWebSection(pendingScrollSectionId);
                        pendingScrollSectionId = null;
                    }
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    hadMainFrameError = true;
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    if (!showingHomeScreen) {
                        offlineOverlay.setVisibility(View.VISIBLE);
                    }
                    updateNetworkBadge();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (!showingHomeScreen && newProgress < 100) {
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

        screenSizeBtn.setOnClickListener(v -> {
            updateNetworkBadge();
            displaySheetOverlay.setVisibility(View.VISIBLE);
        });

        glassBadgeBtn.setOnClickListener(v -> {
            liquidGlassEnabled = !liquidGlassEnabled;
            prefs.edit().putBoolean(KEY_LIQUID_GLASS, liquidGlassEnabled).apply();
            syncUiState();
            applyWebUiEnhancements();
            Toast.makeText(this, liquidGlassEnabled ? "iOS Liquid Glass UI ON" : "Classic UI ON", Toast.LENGTH_SHORT).show();
        });

        shareAppBtn.setOnClickListener(v -> sharePortfolio());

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
        displaySheet.setOnClickListener(v -> { /* consume inside taps */ });
        findViewById(R.id.closeSheetBtn).setOnClickListener(v -> displaySheetOverlay.setVisibility(View.GONE));
        findViewById(R.id.resetUiBtn).setOnClickListener(v -> resetDefaults());

        copySiteLinkBtn.setOnClickListener(v -> copyWebsiteLink());
        reloadPageBtn.setOnClickListener(v -> {
            displaySheetOverlay.setVisibility(View.GONE);
            hadMainFrameError = false;
            webView.reload();
        });

        quickWaBtn.setOnClickListener(v -> openExternalUri(Uri.parse("https://wa.me/919673911067")));
        quickCallBtn.setOnClickListener(v -> openExternalUri(Uri.parse("tel:+919373531067")));
        quickMailBtn.setOnClickListener(v -> openExternalUri(Uri.parse("mailto:krushnagujar55@gmail.com")));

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

        switchDarkHud.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (darkHudEnabled != isChecked) {
                darkHudEnabled = isChecked;
                prefs.edit().putBoolean(KEY_DARK_HUD, darkHudEnabled).apply();
                syncUiState();
            }
        });

        switchNightEye.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (nightEyeEnabled != isChecked) {
                nightEyeEnabled = isChecked;
                prefs.edit().putBoolean(KEY_NIGHT_EYE, nightEyeEnabled).apply();
                syncUiState();
            }
        });

        switchKeepAwake.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (keepAwakeEnabled != isChecked) {
                keepAwakeEnabled = isChecked;
                prefs.edit().putBoolean(KEY_KEEP_AWAKE, keepAwakeEnabled).apply();
                syncUiState();
            }
        });

        switchCompactBar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (compactWebHeader != isChecked) {
                compactWebHeader = isChecked;
                prefs.edit().putBoolean(KEY_COMPACT_HEADER, compactWebHeader).apply();
                applyWebUiEnhancements();
            }
        });

        navTabs[0].setOnClickListener(v -> showHomeScreen());
        navTabs[1].setOnClickListener(v -> openWebsiteSection(1, null));
        navTabs[2].setOnClickListener(v -> openWebsiteSection(2, "download-app"));
        navTabs[3].setOnClickListener(v -> openWebsiteSection(3, "estimator"));
        navTabs[4].setOnClickListener(v -> openWebsiteSection(4, "contact"));
    }

    private void resetDefaults() {
        zoomPct = 90;
        liquidGlassEnabled = true;
        darkHudEnabled = false;
        nightEyeEnabled = false;
        keepAwakeEnabled = false;
        compactWebHeader = false;
        hudHidden = false;
        prefs.edit()
            .putInt(KEY_ZOOM_PCT, zoomPct)
            .putBoolean(KEY_LIQUID_GLASS, true)
            .putBoolean(KEY_DARK_HUD, false)
            .putBoolean(KEY_NIGHT_EYE, false)
            .putBoolean(KEY_KEEP_AWAKE, false)
            .putBoolean(KEY_COMPACT_HEADER, false)
            .putBoolean(KEY_HUD_HIDDEN, false)
            .apply();
        syncUiState();
        applyWebUiEnhancements();
        Toast.makeText(this, "App UI reset to defaults", Toast.LENGTH_SHORT).show();
    }

    private void copyWebsiteLink() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Krushna Portfolio", PORTFOLIO_URL));
            Toast.makeText(this, "Website link copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateNetworkBadge() {
        boolean online = isNetworkAvailable();
        netStatusBadge.setText(online ? "● Online" : "● Offline");
        netStatusBadge.setTextColor(ContextCompat.getColor(this, online ? R.color.wc_online : R.color.wc_offline));
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void syncNavTabs() {
        int accent = ContextCompat.getColor(this, darkHudEnabled ? R.color.wc_dark_accent : R.color.wc_accent);
        int text = ContextCompat.getColor(this, darkHudEnabled ? R.color.wc_dark_text : R.color.wc_text);
        int idleRes = darkHudEnabled ? R.drawable.liquid_glass_dark_chip_idle : R.drawable.liquid_glass_chip_idle;
        for (int i = 0; i < navTabs.length; i++) {
            boolean active = (i == activeNavTabIndex);
            navTabs[i].setBackgroundResource(active ? R.drawable.liquid_glass_chip_active : idleRes);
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
        int textCol = ContextCompat.getColor(this, darkHudEnabled ? R.color.wc_dark_text : R.color.wc_text);
        int mutedCol = ContextCompat.getColor(this, darkHudEnabled ? R.color.wc_dark_muted : R.color.wc_muted);
        int accentCol = ContextCompat.getColor(this, darkHudEnabled ? R.color.wc_dark_accent : R.color.wc_accent);
        int pillBg = darkHudEnabled ? R.drawable.liquid_glass_dark_pill : R.drawable.liquid_glass_pill;
        int cardBg = darkHudEnabled ? R.drawable.liquid_glass_dark_card : R.drawable.liquid_glass_card;
        int idleChipBg = darkHudEnabled ? R.drawable.liquid_glass_dark_chip_idle : R.drawable.liquid_glass_chip_idle;
        int screenBg = darkHudEnabled ? R.drawable.liquid_glass_dark_bg : R.drawable.liquid_glass_bg;

        homeScreenOverlay.setBackgroundResource(screenBg);
        offlineOverlay.setBackgroundResource(screenBg);

        homeHeroCard.setBackgroundResource(cardBg);
        homeTileApps.setBackgroundResource(cardBg);
        homeTileEstimate.setBackgroundResource(cardBg);
        homeTileSaved.setBackgroundResource(cardBg);
        homeTileProjects.setBackgroundResource(cardBg);
        homeControlsCard.setBackgroundResource(cardBg);
        homeSocialCard.setBackgroundResource(cardBg);
        offlineCard.setBackgroundResource(cardBg);

        homeOwnerName.setTextColor(textCol);
        homeOwnerRole.setTextColor(mutedCol);
        homeHeroDesc.setTextColor(mutedCol);
        homeWaBtn.setTextColor(accentCol);
        homeCallBtn.setBackgroundResource(idleChipBg);
        homeCallBtn.setTextColor(textCol);
        homeMailBtn.setBackgroundResource(idleChipBg);
        homeMailBtn.setTextColor(textCol);

        homeTileAppsTag.setTextColor(accentCol);
        homeTileAppsTitle.setTextColor(textCol);
        homeTileAppsDesc.setTextColor(mutedCol);
        homeTileEstimateTag.setTextColor(accentCol);
        homeTileEstimateTitle.setTextColor(textCol);
        homeTileEstimateDesc.setTextColor(mutedCol);
        homeTileSavedTag.setTextColor(accentCol);
        homeTileSavedTitle.setTextColor(textCol);
        homeTileSavedDesc.setTextColor(mutedCol);
        homeTileProjectsTag.setTextColor(accentCol);
        homeTileProjectsTitle.setTextColor(textCol);
        homeTileProjectsDesc.setTextColor(mutedCol);

        homeDisplayCardTitle.setTextColor(textCol);
        homeCustomizeBtn.setTextColor(accentCol);
        updatePresetChip(homeScale75Btn, zoomPct <= 80, idleChipBg, textCol, accentCol);
        updatePresetChip(homeScale90Btn, zoomPct > 80 && zoomPct <= 95, idleChipBg, textCol, accentCol);
        updatePresetChip(homeNightToggleBtn, nightEyeEnabled, idleChipBg, textCol, accentCol);
        updatePresetChip(homeDarkGlassBtn, darkHudEnabled, idleChipBg, textCol, accentCol);

        homeSocialTitle.setTextColor(textCol);
        homeGhBtn.setBackgroundResource(idleChipBg);
        homeGhBtn.setTextColor(textCol);
        homeIgBtn.setBackgroundResource(idleChipBg);
        homeIgBtn.setTextColor(textCol);
        homeFbBtn.setBackgroundResource(idleChipBg);
        homeFbBtn.setTextColor(textCol);
        homeSnapBtn.setBackgroundResource(idleChipBg);
        homeSnapBtn.setTextColor(textCol);

        offlineTitleText.setTextColor(textCol);
        offlineDescText.setTextColor(mutedCol);

        topGlassBar.setBackgroundResource(pillBg);
        bottomGlassBar.setBackgroundResource(pillBg);
        restoreBarsPill.setBackgroundResource(pillBg);
        displaySheet.setBackgroundResource(cardBg);

        topBrandTitle.setTextColor(textCol);
        shareAppBtn.setBackgroundResource(idleChipBg);
        shareAppBtn.setTextColor(textCol);
        hideBarsBtn.setBackgroundResource(idleChipBg);
        hideBarsBtn.setTextColor(mutedCol);
        restoreBarsPill.setTextColor(accentCol);

        sheetTitleText.setTextColor(textCol);
        screenSizeLabelText.setTextColor(mutedCol);
        zoomPctValue.setTextColor(accentCol);
        labelLiquidGlass.setTextColor(textCol);
        labelDarkHud.setTextColor(textCol);
        labelNightEye.setTextColor(textCol);
        labelKeepAwake.setTextColor(textCol);
        labelCompactHeader.setTextColor(textCol);
        quickContactTitle.setTextColor(mutedCol);

        copySiteLinkBtn.setBackgroundResource(idleChipBg);
        copySiteLinkBtn.setTextColor(textCol);
        reloadPageBtn.setBackgroundResource(idleChipBg);
        reloadPageBtn.setTextColor(textCol);
        netStatusBadge.setBackgroundResource(idleChipBg);
        quickWaBtn.setTextColor(accentCol);
        quickCallBtn.setBackgroundResource(idleChipBg);
        quickCallBtn.setTextColor(textCol);
        quickMailBtn.setBackgroundResource(idleChipBg);
        quickMailBtn.setTextColor(textCol);

        screenSizeBtn.setText("Aa " + zoomPct + "% ⚙");
        screenSizeBtn.setTextColor(accentCol);
        zoomPctValue.setText(zoomPct + "%");
        zoomSeekBar.setProgress(zoomPct - MIN_ZOOM_PCT);

        glassBadgeBtn.setText(liquidGlassEnabled ? "Glass ON" : "Glass OFF");
        glassBadgeBtn.setBackgroundResource(liquidGlassEnabled ? R.drawable.liquid_glass_chip_active : idleChipBg);
        glassBadgeBtn.setTextColor(liquidGlassEnabled ? accentCol : mutedCol);

        if (switchLiquidGlass.isChecked() != liquidGlassEnabled) switchLiquidGlass.setChecked(liquidGlassEnabled);
        if (switchDarkHud.isChecked() != darkHudEnabled) switchDarkHud.setChecked(darkHudEnabled);
        if (switchNightEye.isChecked() != nightEyeEnabled) switchNightEye.setChecked(nightEyeEnabled);
        if (switchKeepAwake.isChecked() != keepAwakeEnabled) switchKeepAwake.setChecked(keepAwakeEnabled);
        if (switchCompactBar.isChecked() != compactWebHeader) switchCompactBar.setChecked(compactWebHeader);

        updatePresetChip(presetMiniBtn, zoomPct <= 75, idleChipBg, textCol, accentCol);
        updatePresetChip(presetSmallBtn, zoomPct > 75 && zoomPct <= 92, idleChipBg, textCol, accentCol);
        updatePresetChip(presetNormalBtn, zoomPct > 92 && zoomPct <= 107, idleChipBg, textCol, accentCol);
        updatePresetChip(presetLargeBtn, zoomPct > 107, idleChipBg, textCol, accentCol);

        syncNavTabs();
        updateNetworkBadge();

        nightEyeOverlay.setVisibility(nightEyeEnabled ? View.VISIBLE : View.GONE);
        if (keepAwakeEnabled) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        topGlassBar.setVisibility(hudHidden ? View.GONE : View.VISIBLE);
        bottomGlassBar.setVisibility(hudHidden ? View.GONE : View.VISIBLE);
        restoreBarsPill.setVisibility(hudHidden ? View.VISIBLE : View.GONE);
    }

    private void updatePresetChip(TextView chip, boolean active, int idleBg, int textCol, int accentCol) {
        chip.setBackgroundResource(active ? R.drawable.liquid_glass_chip_active : idleBg);
        chip.setTextColor(active ? accentCol : textCol);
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
                } else if (!showingHomeScreen) {
                    if (webView.canGoBack()) {
                        webView.goBack();
                    } else {
                        showHomeScreen();
                    }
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
