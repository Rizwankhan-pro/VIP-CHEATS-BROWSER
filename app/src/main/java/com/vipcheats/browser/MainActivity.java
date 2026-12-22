package com.vipcheats.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "vip_cheats_prefs";
    private static final String KEY_BOOKMARK_URL = "bookmark_url";
    private static final String HOME_URL = "https://vip.local/";

    private EditText urlBar;
    private WebView webView;
    private ScrollView homeDashboard;
    private ProgressBar progressBar;
    private TextView statusLabel;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.parseColor("#0B0B14"));
        getWindow().setNavigationBarColor(Color.parseColor("#0B0B14"));

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0B14"));
        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // --- 1. Top Header Bar ---
        LinearLayout headerBar = new LinearLayout(this);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.CENTER_VERTICAL);
        headerBar.setPadding(dp(12), dp(12), dp(12), dp(8));

        TextView backBtn = createIconButton("←", "#1C1C2E", "#FFFFFF", dp(36));
        backBtn.setOnClickListener(v -> {
            if (webView.getVisibility() == View.VISIBLE && webView.canGoBack()) {
                webView.goBack();
            } else {
                showHome();
            }
        });
        headerBar.addView(backBtn);

        TextView title = new TextView(this);
        title.setText("VIP CHEATS BROWSER ⚡");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        titleParams.setMargins(dp(10), 0, dp(6), 0);
        title.setLayoutParams(titleParams);
        headerBar.addView(title);

        TextView refreshBtn = createIconButton("↻", "#1C1C2E", "#FFFFFF", dp(36));
        refreshBtn.setOnClickListener(v -> {
            if (webView.getVisibility() == View.VISIBLE) {
                webView.reload();
            } else {
                showHome();
            }
        });
        headerBar.addView(refreshBtn);

        TextView bookmarkBtn = createIconButton("★", "#1C1C2E", "#FFD54F", dp(36));
        LinearLayout.LayoutParams bmParams = new LinearLayout.LayoutParams(dp(36), dp(36));
        bmParams.setMargins(dp(6), 0, 0, 0);
        bookmarkBtn.setLayoutParams(bmParams);
        bookmarkBtn.setOnClickListener(v -> showSaveBookmarkDialog());
        headerBar.addView(bookmarkBtn);

        root.addView(headerBar);

        // --- 2. Stylish URL Bar (Direct http/https) ---
        LinearLayout urlContainer = new LinearLayout(this);
        urlContainer.setOrientation(LinearLayout.HORIZONTAL);
        urlContainer.setGravity(Gravity.CENTER_VERTICAL);
        urlContainer.setPadding(dp(10), dp(4), dp(6), dp(4));
        urlContainer.setBackground(createBorderedShape("#151526", "#6B4EFF", dp(16), dp(1)));
        LinearLayout.LayoutParams urlContParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
        );
        urlContParams.setMargins(dp(12), dp(2), dp(12), dp(8));
        urlContainer.setLayoutParams(urlContParams);

        TextView shieldIcon = new TextView(this);
        shieldIcon.setText("🔒 ");
        shieldIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        urlContainer.addView(shieldIcon);

        urlBar = new EditText(this);
        urlBar.setHint("https:// or http:// link...");
        urlBar.setHintTextColor(Color.parseColor("#7A7A9A"));
        urlBar.setTextColor(Color.WHITE);
        urlBar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        urlBar.setSingleLine(true);
        urlBar.setBackgroundColor(Color.TRANSPARENT);
        urlBar.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        urlBar.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlBar.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));
        urlBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                loadDirectLink(urlBar.getText().toString());
                return true;
            }
            return false;
        });
        urlContainer.addView(urlBar);

        Button goBtn = new Button(this);
        goBtn.setText("GO");
        goBtn.setTextColor(Color.WHITE);
        goBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        goBtn.setTypeface(null, Typeface.BOLD);
        goBtn.setAllCaps(true);
        goBtn.setBackground(createGradientShape("#2563EB", "#4F46E5", dp(12)));
        LinearLayout.LayoutParams goParams = new LinearLayout.LayoutParams(dp(56), dp(34));
        goParams.setMargins(dp(6), 0, 0, 0);
        goBtn.setLayoutParams(goParams);
        goBtn.setOnClickListener(v -> loadDirectLink(urlBar.getText().toString()));
        urlContainer.addView(goBtn);

        root.addView(urlContainer);

        // --- 3. Pill Button: CONTINUE BOOKMARK TO BYPASS ACTIVATE ---
        Button continueBtn = new Button(this);
        continueBtn.setText("CONTINUE BOOKMARK TO BYPASS ACTIVATE ⚡");
        continueBtn.setTextColor(Color.WHITE);
        continueBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        continueBtn.setTypeface(null, Typeface.BOLD);
        continueBtn.setBackground(createBorderedGradientShape("#1D4ED8", "#3B82F6", "#FACC15", dp(22), dp(1)));
        LinearLayout.LayoutParams contBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42)
        );
        contBtnParams.setMargins(dp(16), dp(2), dp(16), dp(8));
        continueBtn.setLayoutParams(contBtnParams);
        continueBtn.setOnClickListener(v -> openSavedBookmark());
        root.addView(continueBtn);

        // Progress bar
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3)
        ));

        // --- 4. Content Container (Home Dashboard + WebView) ---
        FrameLayout contentFrame = new FrameLayout(this);
        contentFrame.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));

        homeDashboard = buildHomeDashboard();
        contentFrame.addView(homeDashboard);

        webView = new WebView(this);
        webView.setVisibility(View.GONE);
        setupWebView(webView);
        contentFrame.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        root.addView(contentFrame);

        // --- 5. Bottom Status Bar ---
        statusLabel = new TextView(this);
        statusLabel.setText("VIP Cheats Browser • Direct HTTP/HTTPS Mode");
        statusLabel.setTextColor(Color.parseColor("#8E8EA8"));
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        statusLabel.setGravity(Gravity.CENTER);
        statusLabel.setPadding(dp(8), dp(6), dp(8), dp(6));
        statusLabel.setBackgroundColor(Color.parseColor("#08080F"));
        root.addView(statusLabel);

        setContentView(root);
        urlBar.setText(HOME_URL);
    }

    private ScrollView buildHomeDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B0B14"));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(dp(18), dp(24), dp(18), dp(24));

        // Rounded Dark Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(20), dp(28), dp(20), dp(28));
        card.setBackground(createBorderedShape("#121222", "#262642", dp(24), dp(1)));
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView logoText = new TextView(this);
        logoText.setText("VIP CHEATS");
        logoText.setTextColor(Color.WHITE);
        logoText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        logoText.setTypeface(null, Typeface.BOLD);
        card.addView(logoText);

        TextView subLogo = new TextView(this);
        subLogo.setText("PREMIUM BROWSER");
        subLogo.setTextColor(Color.parseColor("#8B7BFF"));
        subLogo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subLogo.setLetterSpacing(0.2f);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subParams.setMargins(0, dp(2), 0, dp(22));
        subLogo.setLayoutParams(subParams);
        card.addView(subLogo);

        // Purple-Pink Gradient Bypass Activate Card Button
        LinearLayout bypassCard = new LinearLayout(this);
        bypassCard.setOrientation(LinearLayout.VERTICAL);
        bypassCard.setGravity(Gravity.CENTER);
        bypassCard.setPadding(dp(18), dp(22), dp(18), dp(22));
        bypassCard.setBackground(createGradientShape("#7E22CE", "#D946EF", dp(20)));
        bypassCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        bypassCard.setOnClickListener(v -> openSavedBookmark());

        TextView bypassTitle = new TextView(this);
        bypassTitle.setText("⚡ BYPASS ACTIVATE");
        bypassTitle.setTextColor(Color.WHITE);
        bypassTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        bypassTitle.setTypeface(null, Typeface.BOLD);
        bypassCard.addView(bypassTitle);

        TextView bypassSub = new TextView(this);
        bypassSub.setText("VIP Browser Feature");
        bypassSub.setTextColor(Color.parseColor("#F3E8FF"));
        bypassSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams bsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bsParams.setMargins(0, dp(6), 0, dp(8));
        bypassSub.setLayoutParams(bsParams);
        bypassCard.addView(bypassSub);

        TextView bypassNote = new TextView(this);
        bypassNote.setText("Direct link mode enabled • Tap to open saved bookmark");
        bypassNote.setTextColor(Color.parseColor("#FAF5FF"));
        bypassNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        bypassNote.setGravity(Gravity.CENTER);
        bypassCard.addView(bypassNote);

        card.addView(bypassCard);

        // Quick Access Section
        TextView quickTitle = new TextView(this);
        quickTitle.setText("Quick access");
        quickTitle.setTextColor(Color.WHITE);
        quickTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        quickTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams qtParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        qtParams.setMargins(0, dp(26), 0, dp(6));
        quickTitle.setLayoutParams(qtParams);
        card.addView(quickTitle);

        TextView quickDesc = new TextView(this);
        quickDesc.setText("Enter any direct https:// or http:// link above, or save your bookmark below.");
        quickDesc.setTextColor(Color.parseColor("#A1A1B5"));
        quickDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams qdParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        qdParams.setMargins(0, 0, 0, dp(16));
        quickDesc.setLayoutParams(qdParams);
        card.addView(quickDesc);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        Button googleBtn = new Button(this);
        googleBtn.setText("🔍 Google Search");
        googleBtn.setTextColor(Color.WHITE);
        googleBtn.setAllCaps(false);
        googleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        googleBtn.setBackground(createGradientShape("#6D28D9", "#8B5CF6", dp(16)));
        LinearLayout.LayoutParams gbParams = new LinearLayout.LayoutParams(0, dp(42), 1f);
        gbParams.setMargins(0, 0, dp(8), 0);
        googleBtn.setLayoutParams(gbParams);
        googleBtn.setOnClickListener(v -> loadDirectLink("https://www.google.com/"));
        actionRow.addView(googleBtn);

        Button directBtn = new Button(this);
        directBtn.setText("🔗 Direct Link");
        directBtn.setTextColor(Color.WHITE);
        directBtn.setAllCaps(false);
        directBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        directBtn.setBackground(createBorderedShape("#1C1C30", "#3B3B5C", dp(16), dp(1)));
        LinearLayout.LayoutParams dbParams = new LinearLayout.LayoutParams(0, dp(42), 1f);
        dbParams.setMargins(dp(8), 0, 0, 0);
        directBtn.setLayoutParams(dbParams);
        directBtn.setOnClickListener(v -> showSaveBookmarkDialog());
        actionRow.addView(directBtn);

        card.addView(actionRow);
        container.addView(card);
        scroll.addView(container);
        return scroll;
    }

    private void setupWebView(WebView wv) {
        WebSettings settings = wv.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                urlBar.setText(url);
                statusLabel.setText("Loaded: " + url);
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }

    /**
     * Direct Link Loader: strictly handles https:// and http:// links cleanly.
     */
    private void loadDirectLink(String rawInput) {
        String input = rawInput.trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Enter https:// or http:// link", Toast.LENGTH_SHORT).show();
            return;
        }
        if (input.equalsIgnoreCase(HOME_URL)) {
            showHome();
            return;
        }

        String targetUrl;
        if (input.startsWith("https://") || input.startsWith("http://")) {
            targetUrl = input;
        } else {
            // Treat bare domains as https:// directly
            targetUrl = "https://" + input;
        }

        homeDashboard.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        urlBar.setText(targetUrl);
        webView.loadUrl(targetUrl);
    }

    private void showHome() {
        webView.setVisibility(View.GONE);
        homeDashboard.setVisibility(View.VISIBLE);
        urlBar.setText(HOME_URL);
        statusLabel.setText("VIP Cheats Browser • Home");
    }

    private void openSavedBookmark() {
        String saved = prefs.getString(KEY_BOOKMARK_URL, "https://www.google.com/");
        loadDirectLink(saved);
    }

    private void showSaveBookmarkDialog() {
        EditText input = new EditText(this);
        input.setHint("https://example.com");
        String current = prefs.getString(KEY_BOOKMARK_URL, "https://www.google.com/");
        input.setText(current);
        input.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Save Direct Link Bookmark")
                .setMessage("Enter the https:// or http:// URL for the Bypass Activate button:")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String url = input.getText().toString().trim();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }
                    prefs.edit().putString(KEY_BOOKMARK_URL, url).apply();
                    Toast.makeText(this, "Bookmark saved!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private TextView createIconButton(String symbol, String bgHex, String textHex, int sizePx) {
        TextView tv = new TextView(this);
        tv.setText(symbol);
        tv.setTextColor(Color.parseColor(textHex));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(createBorderedShape(bgHex, "#2C2C46", dp(10), dp(1)));
        tv.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        return tv;
    }

    private GradientDrawable createGradientShape(String startHex, String endHex, int radiusPx) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor(startHex), Color.parseColor(endHex)}
        );
        d.setCornerRadius(radiusPx);
        return d;
    }

    private GradientDrawable createBorderedShape(String fillHex, String strokeHex, int radiusPx, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(fillHex));
        d.setCornerRadius(radiusPx);
        d.setStroke(strokeWidth, Color.parseColor(strokeHex));
        return d;
    }

    private GradientDrawable createBorderedGradientShape(String startHex, String endHex, String strokeHex, int radiusPx, int strokeWidth) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor(startHex), Color.parseColor(endHex)}
        );
        d.setCornerRadius(radiusPx);
        d.setStroke(strokeWidth, Color.parseColor(strokeHex));
        return d;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()
        );
    }

    @Override
    public void onBackPressed() {
        if (webView.getVisibility() == View.VISIBLE && webView.canGoBack()) {
            webView.goBack();
        } else if (webView.getVisibility() == View.VISIBLE) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }
}
