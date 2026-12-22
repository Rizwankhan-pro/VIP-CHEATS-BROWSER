package com.vipcheats.browser;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import android.content.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import android.graphics.drawable.GradientDrawable;


public class MainActivity extends Activity {
    private LinearLayout root, toolbar, bottom;
    private EditText address;
    private FrameLayout pageFrame;
    private final ArrayList<WebView> tabs = new ArrayList<>();
    private int currentTab = 0;
    private final ArrayList<String[]> bookmarks = new ArrayList<>();
    private android.content.SharedPreferences prefs;
    private final int BG = Color.rgb(15, 17, 27);
    private final int PANEL = Color.rgb(32, 35, 51);
    private final int PURPLE = Color.rgb(190, 130, 255);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("vip_browser", MODE_PRIVATE);
        loadBookmarks();
        buildUi();
        addTab(true);
    }

    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG); setContentView(root);

        LinearLayout brand = new LinearLayout(this);
        brand.setPadding(16, 12, 16, 8); brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = label("✦  VIP CHEATS BROWSER", 18, Color.WHITE);
        logo.setGravity(Gravity.CENTER_VERTICAL); brand.addView(logo,
            new LinearLayout.LayoutParams(0, -2, 1));
        TextView menu = label("⋮", 28, PURPLE);
        menu.setOnClickListener(v -> showMenu());
        brand.addView(menu, new LinearLayout.LayoutParams(42, 42));
        root.addView(brand);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setPadding(12, 4, 12, 10); searchRow.setGravity(Gravity.CENTER_VERTICAL);
        address = new EditText(this); address.setSingleLine(true);
        address.setTextColor(Color.WHITE); address.setHintTextColor(Color.LTGRAY);
        address.setHint("Search or enter website");
        address.setTextSize(14); address.setPadding(14, 0, 10, 0);
        address.setBackground(shape(PANEL, 28));
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        searchRow.addView(address, new LinearLayout.LayoutParams(0, 48, 1));
        TextView go = label("GO", 13, Color.WHITE);
        go.setBackground(shape(Color.rgb(116, 65, 175), 24));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(54, 44);
        gp.leftMargin = 8; searchRow.addView(go, gp);
        go.setOnClickListener(v -> navigate(address.getText().toString()));
        address.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_GO ||
                (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                navigate(address.getText().toString()); return true;
            } return false;
        });
        root.addView(searchRow);

        pageFrame = new FrameLayout(this);
        root.addView(pageFrame, new LinearLayout.LayoutParams(-1, 0, 1));

        bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER); bottom.setPadding(4, 6, 4, 6);
        bottom.setBackgroundColor(Color.rgb(24, 26, 39));
        root.addView(bottom, new LinearLayout.LayoutParams(-1, 56));
        addBottomButton("⌂", "Home", () -> showHome());
        addBottomButton("‹", "Back", () -> { if (web()!=null && web().canGoBack()) web().goBack(); });
        addBottomButton("↻", "Reload", () -> { if(web()!=null) web().reload(); });
        addBottomButton("☆", "Bookmark", () -> saveCurrentBookmark());
        addBottomButton("▢", "Tabs", () -> showTabs());
    }

    private void addBottomButton(String symbol, String name, Runnable action) {
        LinearLayout item = new LinearLayout(this); item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER); TextView a = label(symbol, 22, PURPLE);
        TextView b = label(name, 10, Color.LTGRAY);
        item.addView(a); item.addView(b);
        item.setOnClickListener(v -> action.run());
        bottom.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private WebView web() { return tabs.size() > currentTab ? tabs.get(currentTab) : null; }

    private void addTab(boolean home) {
        WebView w = new WebView(this);
        w.setBackgroundColor(Color.WHITE);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSafeBrowsingEnabled(true);
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                String u = req.getUrl().toString();
                if (u.startsWith("http://") || u.startsWith("https://")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, req.getUrl())); }
                catch(Exception ignored) {}
                return true;
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (view == web()) address.setText(url.equals("about:blank") ? "" : url);
            }
        });
        tabs.add(w); currentTab = tabs.size()-1;
        pageFrame.removeAllViews();
        pageFrame.addView(w, new FrameLayout.LayoutParams(-1,-1));
        if (home) showHome(); else w.loadUrl("about:blank");
        updateTabCount();
    }

    private void updateTabCount() { /* tab count is shown in the tab switcher */ }

    private void navigate(String raw) {
        String q = raw.trim(); if (q.isEmpty()) return;
        if (!q.matches("(?i)^https?://.*")) {
            if (q.contains(" ") || !q.contains(".")) q = "https://www.google.com/search?q=" + android.net.Uri.encode(q);
            else q = "https://" + q;
        }
        web().loadUrl(q);
    }

    private void showHome() {
        String html = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head>" +
          "<body style='margin:0;background:#10121d;color:white;font-family:Arial;padding:22px'>" +
          "<div style='text-align:center;margin:30px 0 22px'><div style='font-size:26px;font-weight:bold'>VIP CHEATS</div>" +
          "<div style='color:#b98aff;letter-spacing:3px;font-size:12px'>BROWSER</div></div>" +
          "<div style='background:linear-gradient(120deg,#542b83,#b34e9c);padding:22px;border-radius:18px;text-align:center'>" +
          "<div style='font-size:22px;font-weight:bold'>⚡ BYPASS ACTIVATE</div>" +
          "<div style='font-size:12px;margin-top:8px;color:#f1ddff'>VIP Browser Feature</div>" +
          "<div style='font-size:11px;margin-top:14px;color:#fff'>Activation is limited to verified, authorized features.</div></div>" +
          "<h3 style='margin-top:30px'>Quick access</h3><p style='color:#b9b9c9'>Use the bookmark button below to save any page.</p>" +
          "<button onclick=\"location.href='https://www.google.com'\" style='padding:12px 18px;border:0;border-radius:20px;background:#7544aa;color:white'>Google Search</button>" +
          "</body></html>";
        web().loadDataWithBaseURL("https://vip.local/", html, "text/html", "UTF-8", null);
        address.setText("");
    }

    private void saveCurrentBookmark() {
        WebView w = web(); if (w == null) return;
        String url = w.getUrl(); String title = w.getTitle();
        if (url == null || url.startsWith("about:") || url.startsWith("data:") || url.contains("vip.local")) {
            Toast.makeText(this, "Open a webpage first", Toast.LENGTH_SHORT).show(); return;
        }
        if (title == null || title.trim().isEmpty()) title = url;
        for (String[] b : bookmarks) if (b[1].equals(url)) {
            Toast.makeText(this, "Already bookmarked", Toast.LENGTH_SHORT).show(); return;
        }
        bookmarks.add(new String[]{title, url}); persistBookmarks();
        Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show();
    }

    private void loadBookmarks() {
        try {
            JSONArray a = new JSONArray(prefs.getString("bookmarks", "[]"));
            for (int i=0;i<a.length();i++) {
                JSONObject o = a.getJSONObject(i);
                bookmarks.add(new String[]{o.optString("title"), o.optString("url")});
            }
        } catch(Exception ignored) {}
    }

    private void persistBookmarks() {
        JSONArray a = new JSONArray();
        try { for(String[] b:bookmarks) { JSONObject o=new JSONObject(); o.put("title",b[0]); o.put("url",b[1]); a.put(o); } }
        catch(Exception ignored) {}
        prefs.edit().putString("bookmarks", a.toString()).apply();
    }

    private void showBookmarks() {
        if (bookmarks.isEmpty()) { new AlertDialog.Builder(this).setMessage("No bookmarks saved yet.")
            .setPositiveButton("OK",null).show(); return; }
        String[] names = new String[bookmarks.size()];
        for(int i=0;i<names.length;i++) names[i]=bookmarks.get(i)[0];
        new AlertDialog.Builder(this).setTitle("Saved Bookmarks").setItems(names,(d,which)->{
            web().loadUrl(bookmarks.get(which)[1]);
        }).setNegativeButton("Close",null).setNeutralButton("Manage", (d,w)->manageBookmarks()).show();
    }

    private void manageBookmarks() {
        if (bookmarks.isEmpty()) return;
        String[] names = new String[bookmarks.size()];
        for(int i=0;i<names.length;i++) names[i]=bookmarks.get(i)[0] + "\n" + bookmarks.get(i)[1];
        new AlertDialog.Builder(this).setTitle("Remove bookmark").setItems(names,(d,which)->{
            bookmarks.remove(which); persistBookmarks(); Toast.makeText(this,"Bookmark removed",Toast.LENGTH_SHORT).show();
        }).setNegativeButton("Close",null).show();
    }

    private void showTabs() {
        String[] names = new String[tabs.size()+1];
        for(int i=0;i<tabs.size();i++) names[i]="Tab "+(i+1)+(i==currentTab?"  • current":"");
        names[tabs.size()]="＋ New tab";
        new AlertDialog.Builder(this).setTitle("Open tabs").setItems(names,(d,which)->{
            if(which==tabs.size()) addTab(true);
            else { currentTab=which; pageFrame.removeAllViews(); pageFrame.addView(web(),new FrameLayout.LayoutParams(-1,-1)); }
        }).setNegativeButton("Close",null).show();
    }

    private void showMenu() {
        String[] items={"Bookmarks","New tab","Home","Close current tab"};
        new AlertDialog.Builder(this).setTitle("VIP Browser Menu").setItems(items,(d,n)->{
            if(n==0) showBookmarks(); else if(n==1) addTab(true); else if(n==2) showHome();
            else if(tabs.size()>1) { tabs.remove(currentTab).destroy(); currentTab=Math.max(0,currentTab-1);
                pageFrame.removeAllViews(); pageFrame.addView(web(),new FrameLayout.LayoutParams(-1,-1)); }
            else showHome();
        }).show();
    }

    @Override public void onBackPressed() {
        if(web()!=null && web().canGoBack()) web().goBack(); else showHome();
    }
}
