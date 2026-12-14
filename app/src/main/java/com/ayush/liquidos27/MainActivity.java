package com.ayush.liquidos27;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * LIQUID OS 27 - v0.1 home-screen prototype.
 *
 * Wallpaper-backed translucent surfaces are used as a low-cost first step.
 * This is not yet true live backdrop refraction; that requires a separate,
 * measured rendering implementation.
 */
public class MainActivity extends Activity {
    private final int primary = Color.WHITE;
    private final int secondary = 0xD9FFFFFF;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(0x330B1220);
        getWindow().getDecorView().setSystemUiVisibility(0);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0x1607111D);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setPadding(dp(22), dp(28), dp(22), dp(24));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        TextView brand = text("LIQUID OS", 12, secondary, true);
        brand.setLetterSpacing(0.22f);
        page.addView(brand);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(primary);
        clock.setTextSize(62);
        clock.setTypeface(android.graphics.Typeface.create("sans-serif-light", 0));
        clock.setIncludeFontPadding(false);
        clock.setPadding(0, dp(5), 0, 0);
        page.addView(clock);

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE, d MMMM");
        date.setFormat24Hour("EEEE, d MMMM");
        date.setTextColor(secondary);
        date.setTextSize(15);
        date.setTypeface(android.graphics.Typeface.create("sans-serif", 0));
        page.addView(date);

        GlassSurface weather = new GlassSurface();
        weather.setPadding(dp(18), dp(15), dp(18), dp(15));
        LinearLayout weatherContent = new LinearLayout(this);
        weatherContent.setOrientation(LinearLayout.VERTICAL);
        TextView weatherLabel = text("WEATHER", 10, secondary, true);
        weatherLabel.setLetterSpacing(0.15f);
        TextView weatherValue = text("Your day, at a glance", 18, primary, false);
        weatherValue.setPadding(0, dp(7), 0, dp(3));
        TextView weatherHint = text("Weather service coming in a later update", 12, secondary, false);
        weatherContent.addView(weatherLabel);
        weatherContent.addView(weatherValue);
        weatherContent.addView(weatherHint);
        weather.addView(weatherContent);
        LinearLayout.LayoutParams weatherParams = new LinearLayout.LayoutParams(-1, -2);
        weatherParams.topMargin = dp(22);
        page.addView(weather, weatherParams);

        GlassSurface battery = new GlassSurface();
        battery.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView batteryText = text(getBatteryLabel(), 13, primary, true);
        battery.addView(batteryText);
        LinearLayout.LayoutParams batteryParams = new LinearLayout.LayoutParams(-1, -2);
        batteryParams.topMargin = dp(10);
        page.addView(battery, batteryParams);

        TextView favouritesTitle = text("Favourites", 18, primary, true);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(28);
        sectionParams.bottomMargin = dp(10);
        page.addView(favouritesTitle, sectionParams);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(dp(8), dp(10), dp(8), dp(10));
        GlassSurface dockSurface = new GlassSurface();
        dockSurface.addView(dock);
        addDockApps(dock);
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(-1, -2);
        page.addView(dockSurface, dockParams);

        LinearLayout appHeader = new LinearLayout(this);
        appHeader.setGravity(Gravity.CENTER_VERTICAL);
        appHeader.setOrientation(LinearLayout.HORIZONTAL);
        TextView appsTitle = text("Your apps", 18, primary, true);
        appHeader.addView(appsTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView allApps = text("See all  ›", 13, secondary, true);
        allApps.setPadding(dp(8), dp(8), 0, dp(8));
        allApps.setOnClickListener(v -> showAllApps());
        appHeader.addView(allApps);
        LinearLayout.LayoutParams appHeaderParams = new LinearLayout.LayoutParams(-1, -2);
        appHeaderParams.topMargin = dp(26);
        appHeaderParams.bottomMargin = dp(8);
        page.addView(appHeader, appHeaderParams);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        addAppTiles(grid, 12);
        page.addView(grid);

        TextView footer = text("Made to feel calm.", 12, 0xBFFFFFFF, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(22);
        page.addView(footer, footerParams);

        scroll.addView(page);
        root.addView(scroll);
        setContentView(root);
    }

    private void addDockApps(LinearLayout dock) {
        List<ResolveInfo> apps = getLaunchableApps();
        String[] preferred = {"com.android.dialer", "com.google.android.dialer",
                "com.google.android.apps.messaging", "com.android.mms",
                "com.android.camera2", "com.google.android.GoogleCamera",
                "com.android.chrome"};
        int added = 0;
        for (String pkg : preferred) {
            for (ResolveInfo info : apps) {
                if (pkg.equals(info.activityInfo.packageName) && added < 4) {
                    dock.addView(appIcon(info, true), new LinearLayout.LayoutParams(0, dp(68), 1));
                    added++;
                    break;
                }
            }
        }
        for (ResolveInfo info : apps) {
            if (added >= 4) break;
            dock.addView(appIcon(info, true), new LinearLayout.LayoutParams(0, dp(68), 1));
            added++;
        }
    }

    private void addAppTiles(GridLayout grid, int limit) {
        List<ResolveInfo> apps = getLaunchableApps();
        int count = Math.min(limit, apps.size());
        for (int i = 0; i < count; i++) {
            ResolveInfo info = apps.get(i);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(94);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(appIcon(info, false), params);
        }
    }

    private View appIcon(ResolveInfo info, boolean dockMode) {
        LinearLayout tile = new LinearLayout(this);
        tile.setGravity(Gravity.CENTER);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(3), dp(5), dp(3), dp(5));

        TextView icon = new TextView(this);
        icon.setGravity(Gravity.CENTER);
        icon.setCompoundDrawablePadding(dp(4));
        android.graphics.drawable.Drawable drawable = info.loadIcon(getPackageManager());
        drawable.setBounds(0, 0, dp(dockMode ? 42 : 40), dp(dockMode ? 42 : 40));
        icon.setCompoundDrawables(null, drawable, null, null);
        tile.addView(icon, new LinearLayout.LayoutParams(-1, dp(52)));

        if (!dockMode) {
            TextView name = text(String.valueOf(info.loadLabel(getPackageManager())), 10, primary, false);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(1);
            tile.addView(name, new LinearLayout.LayoutParams(-1, -2));
        }

        tile.setOnClickListener(v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
            if (launch != null) startActivity(launch);
        });
        return tile;
    }

    private List<ResolveInfo> getLaunchableApps() {
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, (a, b) -> String.valueOf(a.loadLabel(getPackageManager()))
                .compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager()))));
        return apps;
    }

    private void showAllApps() {
        List<ResolveInfo> apps = getLaunchableApps();
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(18), dp(12), dp(18), dp(12));
        for (ResolveInfo info : apps) {
            TextView row = text(String.valueOf(info.loadLabel(getPackageManager())), 16, Color.WHITE, false);
            row.setPadding(dp(8), dp(13), dp(8), dp(13));
            row.setOnClickListener(v -> {
                Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
                if (launch != null) startActivity(launch);
            });
            list.addView(row);
        }
        scroll.addView(list);
        new android.app.AlertDialog.Builder(this)
                .setTitle("All apps")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .show();
    }

    private String getBatteryLabel() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) return "Battery information unavailable";
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) return "Battery information unavailable";
        int percent = Math.round(level * 100f / scale);
        return "Battery     " + percent + "%";
    }

    private TextView text(String value, float size, int color, boolean medium) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(android.graphics.Typeface.create(
                medium ? "sans-serif-medium" : "sans-serif", 0));
        return view;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Wallpaper-backed translucent surface with a restrained edge highlight. */
    private class GlassSurface extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();

        GlassSurface() {
            super(MainActivity.this);
            setWillNotDraw(false);
            setClipToPadding(false);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            bounds.set(0, 0, getWidth(), getHeight());
            float radius = dp(24);
            paint.setShader(new LinearGradient(0, 0, getWidth(), getHeight(),
                    new int[]{0x48FFFFFF, 0x1CDDEEFF, 0x30FFFFFF},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(0x58FFFFFF);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
