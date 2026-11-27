package com.jarvis.home;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;
import android.text.TextWatcher;
import android.text.Editable;
import java.text.SimpleDateFormat;
import java.util.*;

public class HomeActivity extends Activity {
    LinearLayout appList;
    EditText search;
    TextView clock, date;
    ArrayList<ResolveInfo> allApps = new ArrayList<>();
    PackageManager pm;

    int cyan = Color.rgb(74, 232, 255);
    int pale = Color.rgb(210, 248, 255);
    int muted = Color.rgb(103, 164, 190);
    int panel = Color.rgb(5, 22, 36);

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.rgb(2, 8, 17));
        getWindow().setNavigationBarColor(Color.rgb(2, 8, 17));
        getWindow().getDecorView().setSystemUiVisibility(0);
        pm = getPackageManager();
        buildUI();
        loadApps();
        renderApps("");
        updateClock();
        new android.os.Handler().postDelayed(new Runnable() {
            public void run() { updateClock(); new android.os.Handler().postDelayed(this, 1000); }
        }, 1000);
    }

    GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(18);
        d.setStroke(1, stroke);
        return d;
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    void buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(22));
        root.setBackgroundColor(Color.rgb(2, 8, 17));
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("J.A.R.V.I.S.", 22, cyan, true); logo.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        top.addView(logo, new LinearLayout.LayoutParams(0, dp(44), 1));
        top.addView(text("● SYSTEM ONLINE", 10, Color.rgb(103,255,211), true));
        root.addView(top);

        View line = new View(this); line.setBackgroundColor(Color.rgb(28,91,119));
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));

        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(bg(panel, Color.rgb(31,100,133)));
        LinearLayout heroCol = new LinearLayout(this); heroCol.setOrientation(LinearLayout.VERTICAL); heroCol.setGravity(Gravity.CENTER);
        HudView hud = new HudView(this);
        heroCol.addView(hud, new LinearLayout.LayoutParams(dp(220), dp(220)));
        clock = text("--:--", 38, pale, true);
        date = text("LOCAL INTELLIGENCE SYSTEM", 10, muted, false);
        heroCol.addView(clock); heroCol.addView(date);
        hero.addView(heroCol);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(340)); hp.setMargins(0, dp(18), 0, dp(14));
        root.addView(hero, hp);

        LinearLayout stat = new LinearLayout(this); stat.setOrientation(LinearLayout.HORIZONTAL);
        stat.setBackground(bg(panel, Color.rgb(26,77,101)));
        stat.addView(text("LOCAL HUD  •  DEVICE MODE", 11, cyan, true), new LinearLayout.LayoutParams(-1, dp(48)));
        root.addView(stat);

        TextView appsTitle = text("◈  APPLICATION MATRIX", 12, cyan, true);
        appsTitle.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, dp(46)); at.setMargins(0, dp(10), 0, 0);
        root.addView(appsTitle, at);

        search = new EditText(this); search.setSingleLine(true); search.setTextColor(pale); search.setHintTextColor(muted);
        search.setHint("Search apps…"); search.setTextSize(14); search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(bg(Color.rgb(4,17,29), Color.rgb(37,107,139)));
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        appList = new LinearLayout(this); appList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(8), 0, 0);
        root.addView(appList, lp);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){renderApps(s.toString());}
            public void afterTextChanged(Editable e){}
        });
        root.addView(text("HOME INTERFACE • JARVIS LAUNCHER", 9, muted, false), new LinearLayout.LayoutParams(-1, dp(40)));
    }

    void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
        Collections.sort(list, new ResolveInfo.DisplayNameComparator(pm));
        allApps.clear(); allApps.addAll(list);
    }

    void renderApps(String query) {
        if (appList == null) return;
        appList.removeAllViews();
        String q = query.toLowerCase(Locale.ROOT).trim();
        int count = 0;
        for (ResolveInfo ri : allApps) {
            String label = ri.loadLabel(pm).toString();
            if (!label.toLowerCase(Locale.ROOT).contains(q)) continue;
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(7), dp(10), dp(7)); row.setBackground(bg(Color.rgb(4,18,30), Color.rgb(22,67,90)));
            ImageView icon = new ImageView(this); icon.setImageDrawable(ri.loadIcon(pm));
            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
            TextView name = text(label.toUpperCase(Locale.ROOT), 13, pale, true);
            name.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL); name.setPadding(dp(12),0,0,0);
            row.addView(name, new LinearLayout.LayoutParams(0, dp(48), 1));
            TextView launch = text("OPEN ↗", 10, cyan, true); row.addView(launch, new LinearLayout.LayoutParams(dp(55), dp(48)));
            row.setOnClickListener(v -> {
                Intent launchIntent = pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
                if (launchIntent != null) { launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launchIntent); }
            });
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.setMargins(0, 0, 0, dp(7));
            appList.addView(row, rp); count++;
        }
        if (count == 0) appList.addView(text("NO MATCH FOUND", 12, muted, false));
    }

    void updateClock() {
        if (clock != null) {
            clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
            date.setText(new SimpleDateFormat("EEE • dd MMM yyyy", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault()));
        }
    }
    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    class HudView extends View {
        Paint p = new Paint(3);
        HudView(Activity c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        void circle(Canvas c,float r,boolean dashed,int alpha) {
            p.setColor(Color.argb(alpha,75,232,255)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1));
            if(dashed) p.setPathEffect(new android.graphics.DashPathEffect(new float[]{dp(4),dp(5)},0)); else p.setPathEffect(null);
            c.drawCircle(getWidth()/2f,getHeight()/2f,r,p); p.setPathEffect(null);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float cx=getWidth()/2f, cy=getHeight()/2f;
            p.setColor(Color.argb(30,0,190,255)); p.setStyle(Paint.Style.FILL); c.drawCircle(cx,cy,dp(58),p);
            circle(c,dp(100),true,170); circle(c,dp(82),false,210); circle(c,dp(64),true,150);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(78,232,255)); p.setShadowLayer(dp(20),0,0,Color.BLUE);
            c.drawCircle(cx,cy,dp(28),p); p.clearShadowLayer();
            p.setColor(Color.WHITE); p.setTextSize(dp(11)); p.setTextAlign(Paint.Align.CENTER);
            c.drawText("AI CORE",cx,cy+dp(4),p);
            p.setColor(Color.rgb(64,191,230)); p.setTextSize(dp(9));
            c.drawText("◈  JARVIS  ◈",cx,dp(14),p);
            c.drawText("ONLINE",cx,getHeight()-dp(10),p);
        }
    }
}
