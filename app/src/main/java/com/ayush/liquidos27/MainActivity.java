package com.ayush.liquidos27;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.app.WallpaperManager;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * LIQUID OS 27 v0.4 — first-party widget foundations.
 * Glass is wallpaper-backed translucency, not true live backdrop refraction.
 */
public class MainActivity extends Activity {
    private static final String PREFS = "liquid_launcher";
    private static final String KEY_COLUMNS = "columns";
    private static final String KEY_FAVOURITES = "favourites";
    private static final String KEY_REDUCED_GLASS = "reduced_glass";
    private int primary = Color.WHITE;
    private int secondary = 0xD9FFFFFF;
    private int wallpaperTint = 0xFF9DB7CC;
    private boolean reducedGlass = false;
    private final List<GlassSurface> glassSurfaces = new ArrayList<>();
    private SharedPreferences preferences;
    private TextView batteryPercent;
    private TextView batteryStatus;
    private BatteryGlyph batteryGlyph;
    private boolean batteryReceiverRegistered = false;
    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { updateBatteryWidget(intent); }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        reducedGlass = preferences.getBoolean(KEY_REDUCED_GLASS, false);
        readWallpaperPalette();
        renderHome();
    }


    // Sample a tiny wallpaper bitmap once per launcher creation; this is a palette estimate, not live refraction.
    private void readWallpaperPalette() {
        try {
            Drawable wallpaper = WallpaperManager.getInstance(this).getDrawable();
            if (wallpaper == null) return;
            Bitmap sample = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(sample);
            wallpaper.setBounds(0, 0, 16, 16);
            wallpaper.draw(canvas);
            long r = 0, g = 0, b = 0;
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                int pixel = sample.getPixel(x, y);
                r += Color.red(pixel); g += Color.green(pixel); b += Color.blue(pixel);
            }
            sample.recycle();
            int red = (int)(r / 256), green = (int)(g / 256), blue = (int)(b / 256);
            // Keep most of the wallpaper's hue; only soften it slightly toward a cool neutral.
            wallpaperTint = Color.rgb((red * 3 + 225) / 4, (green * 3 + 235) / 4, (blue * 3 + 245) / 4);
            double light = 0.2126 * red + 0.7152 * green + 0.0722 * blue;
            primary = light > 155 ? 0xFF17212B : Color.WHITE;
            secondary = light > 155 ? 0xCC17212B : 0xD9FFFFFF;
        } catch (Exception ignored) { }
    }

    private void renderHome() {
        glassSurfaces.clear();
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
        scroll.setPadding(dp(22), dp(26), dp(22), dp(22));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("LIQUID OS", 12, secondary, true);
        brand.setLetterSpacing(0.22f);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView settings = text("•••", 21, primary, true);
        settings.setPadding(dp(14), dp(4), dp(4), dp(4));
        settings.setOnClickListener(v -> showSettings());
        top.addView(settings);
        page.addView(top);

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
        page.addView(date);

        GlassSurface weather = new GlassSurface();
        weather.setPadding(dp(18), dp(15), dp(18), dp(15));
        LinearLayout weatherContent = new LinearLayout(this);
        weatherContent.setOrientation(LinearLayout.VERTICAL);
        weatherContent.addView(text("WEATHER", 10, secondary, true));
        TextView weatherValue = text("Your day, at a glance", 18, primary, false);
        weatherValue.setPadding(0, dp(7), 0, dp(3));
        weatherContent.addView(weatherValue);
        weatherContent.addView(text("Live weather arrives in a later update", 12, secondary, false));
        weather.addView(weatherContent);
        LinearLayout.LayoutParams weatherParams = new LinearLayout.LayoutParams(-1, -2);
        weatherParams.topMargin = dp(20);
        page.addView(weather, weatherParams);

        GlassSurface battery = new GlassSurface();
        battery.setPadding(dp(17), dp(13), dp(17), dp(13));
        LinearLayout batteryRow = new LinearLayout(this);
        batteryRow.setGravity(Gravity.CENTER_VERTICAL);
        batteryGlyph = new BatteryGlyph();
        batteryRow.addView(batteryGlyph, new LinearLayout.LayoutParams(dp(43), dp(27)));
        LinearLayout batteryText = new LinearLayout(this);
        batteryText.setOrientation(LinearLayout.VERTICAL);
        batteryText.setPadding(dp(13), 0, 0, 0);
        batteryPercent = text("--%", 20, primary, true);
        batteryStatus = text("Battery status", 11, secondary, false);
        batteryText.addView(batteryPercent);
        batteryText.addView(batteryStatus);
        batteryRow.addView(batteryText, new LinearLayout.LayoutParams(0, -2, 1));
        battery.addView(batteryRow);
        Intent batterySnapshot = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batterySnapshot != null) updateBatteryWidget(batterySnapshot);
        LinearLayout.LayoutParams batteryParams = new LinearLayout.LayoutParams(-1, -2);
        batteryParams.topMargin = dp(10);
        page.addView(battery, batteryParams);

        TextView favouritesTitle = text("Favourites", 18, primary, true);
        LinearLayout.LayoutParams section = new LinearLayout.LayoutParams(-1, -2);
        section.topMargin = dp(25);
        section.bottomMargin = dp(9);
        page.addView(favouritesTitle, section);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        GlassSurface dockSurface = new GlassSurface();
        dockSurface.setPadding(dp(4), dp(4), dp(4), dp(4));
        dockSurface.addView(dock);
        addDockApps(dock);
        page.addView(dockSurface);

        LinearLayout appHeader = new LinearLayout(this);
        appHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView appsTitle = text("Recently available", 18, primary, true);
        appHeader.addView(appsTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView allApps = text("All apps  ↗", 13, secondary, true);
        allApps.setPadding(dp(8), dp(10), 0, dp(10));
        allApps.setOnClickListener(v -> showAppDrawer());
        appHeader.addView(allApps);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(-1, -2);
        headerParams.topMargin = dp(23);
        headerParams.bottomMargin = dp(7);
        page.addView(appHeader, headerParams);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(getColumns());
        addAppTiles(grid, 8);
        page.addView(grid);

        TextView drawerButton = text("⌕     Search and open apps", 15, primary, true);
        drawerButton.setGravity(Gravity.CENTER);
        drawerButton.setPadding(dp(12), dp(14), dp(12), dp(14));
        GlassSurface drawerSurface = new GlassSurface();
        drawerSurface.setPadding(dp(4), dp(2), dp(4), dp(2));
        drawerSurface.addView(drawerButton);
        drawerSurface.setOnClickListener(v -> showAppDrawer());
        LinearLayout.LayoutParams drawerParams = new LinearLayout.LayoutParams(-1, -2);
        drawerParams.topMargin = dp(14);
        page.addView(drawerSurface, drawerParams);

        TextView footer = text("A calmer home for Android.", 12, 0xBFFFFFFF, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(18);
        page.addView(footer, footerParams);

        scroll.addView(page);
        root.addView(scroll);
        setContentView(root);
    }

    private int getColumns() {
        return preferences.getInt(KEY_COLUMNS, 4);
    }

    private void addDockApps(LinearLayout dock) {
        List<ResolveInfo> apps = getLaunchableApps();
        Set<String> added = new HashSet<>();
        List<String> saved = new ArrayList<>(preferences.getStringSet(KEY_FAVOURITES, defaultFavourites(apps)));
        int count = 0;
        for (String pkg : saved) {
            ResolveInfo match = findPackage(apps, pkg);
            if (match != null && added.add(pkg) && count < 5) {
                dock.addView(appIcon(match, true), new LinearLayout.LayoutParams(0, dp(66), 1));
                count++;
            }
        }
        for (ResolveInfo info : apps) {
            if (count >= 5) break;
            String pkg = info.activityInfo.packageName;
            if (added.add(pkg)) {
                dock.addView(appIcon(info, true), new LinearLayout.LayoutParams(0, dp(66), 1));
                count++;
            }
        }
    }

    private Set<String> defaultFavourites(List<ResolveInfo> apps) {
        Set<String> result = new HashSet<>();
        String[] preferred = {"com.android.dialer", "com.google.android.dialer",
                "com.google.android.apps.messaging", "com.android.mms",
                "com.android.camera2", "com.google.android.GoogleCamera",
                "com.android.chrome"};
        for (String pkg : preferred) {
            if (findPackage(apps, pkg) != null && result.size() < 5) result.add(pkg);
        }
        for (ResolveInfo info : apps) {
            if (result.size() >= 5) break;
            result.add(info.activityInfo.packageName);
        }
        return result;
    }

    private ResolveInfo findPackage(List<ResolveInfo> apps, String pkg) {
        for (ResolveInfo info : apps) if (pkg.equals(info.activityInfo.packageName)) return info;
        return null;
    }

    private void addAppTiles(GridLayout grid, int limit) {
        List<ResolveInfo> apps = getLaunchableApps();
        int count = Math.min(limit, apps.size());
        for (int i = 0; i < count; i++) {
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(91);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(appIcon(apps.get(i), false), params);
        }
    }

    private View appIcon(ResolveInfo info, boolean dockMode) {
        LinearLayout tile = new LinearLayout(this);
        tile.setGravity(Gravity.CENTER);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(3), dp(4), dp(3), dp(4));
        TextView icon = new TextView(this);
        icon.setGravity(Gravity.CENTER);
        android.graphics.drawable.Drawable drawable = info.loadIcon(getPackageManager());
        int iconSize = dp(dockMode ? 42 : 40);
        drawable.setBounds(0, 0, iconSize, iconSize);
        icon.setCompoundDrawables(null, drawable, null, null);
        tile.addView(icon, new LinearLayout.LayoutParams(-1, dp(52)));
        if (!dockMode) {
            TextView name = text(String.valueOf(info.loadLabel(getPackageManager())), 10, primary, false);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(1);
            tile.addView(name, new LinearLayout.LayoutParams(-1, -2));
        }
        tile.setOnClickListener(v -> launchApp(info));
        if (dockMode) {
            tile.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setTitle("Favourite")
                        .setMessage("Remove this app from your favourites?")
                        .setPositiveButton("Remove", (d, w) -> {
                            Set<String> favs = new HashSet<>(preferences.getStringSet(KEY_FAVOURITES, defaultFavourites(getLaunchableApps())));
                            favs.remove(info.activityInfo.packageName);
                            preferences.edit().putStringSet(KEY_FAVOURITES, favs).apply();
                            renderHome();
                        }).setNegativeButton("Keep", null).show();
                return true;
            });
        }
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

    private void launchApp(ResolveInfo info) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
        if (launch != null) startActivity(launch);
    }

    private void showAppDrawer() {
        List<ResolveInfo> allApps = getLaunchableApps();
        Dialog dialog = new Dialog(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(18), dp(18), dp(10));
        content.setBackgroundColor(0xFF18212D);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text("All apps", 23, Color.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView close = text("✕", 20, 0xDDFFFFFF, true);
        close.setPadding(dp(12), dp(5), dp(4), dp(5));
        close.setOnClickListener(v -> dialog.dismiss());
        heading.addView(close);
        content.addView(heading);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0x99FFFFFF);
        search.setHint("Search apps");
        search.setCompoundDrawablePadding(dp(8));
        search.setPadding(dp(12), dp(9), dp(12), dp(9));
        content.addView(search, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(getColumns());
        scroll.addView(grid);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(10);
        content.addView(scroll, scrollParams);

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            grid.removeAllViews();
            String term = search.getText().toString().trim().toLowerCase();
            int shown = 0;
            for (ResolveInfo info : allApps) {
                String label = String.valueOf(info.loadLabel(getPackageManager()));
                if (!label.toLowerCase().contains(term)) continue;
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = dp(92);
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                View tile = appIcon(info, false);
                tile.setOnLongClickListener(v -> {
                    Set<String> favs = new HashSet<>(preferences.getStringSet(KEY_FAVOURITES, defaultFavourites(allApps)));
                    favs.add(info.activityInfo.packageName);
                    preferences.edit().putStringSet(KEY_FAVOURITES, favs).apply();
                    dialog.dismiss();
                    renderHome();
                    return true;
                });
                grid.addView(tile, params);
                shown++;
            }
            if (shown == 0) {
                TextView empty = text("No apps found", 14, secondary, false);
                empty.setPadding(dp(8), dp(18), dp(8), dp(18));
                grid.addView(empty);
            }
        };
        refresh[0].run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { refresh[0].run(); }
            public void afterTextChanged(Editable e) {}
        });

        TextView hint = text("Tap to open  •  Hold to add to favourites", 11, 0xBFFFFFFF, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(8), 0, dp(3));
        content.addView(hint);

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
        if (dialog.getWindow() != null) dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
    }

    private void showSettings() {
        Dialog dialog = new Dialog(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(22), dp(20), dp(22), dp(18));
        GradientDrawable panelBackground = new GradientDrawable();
        panelBackground.setColor(0xF21B2634);
        panelBackground.setCornerRadius(dp(28));
        panelBackground.setStroke(dp(1), 0x55FFFFFF);
        panel.setBackground(panelBackground);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("LIQUID settings", 21, Color.WHITE, true);
        heading.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView close = text("✕", 19, 0xCCFFFFFF, true);
        close.setPadding(dp(12), dp(6), 0, dp(6));
        close.setOnClickListener(v -> dialog.dismiss());
        heading.addView(close);
        panel.addView(heading);

        TextView layoutLabel = text("HOME SCREEN", 10, 0xAFFFFFFF, true);
        layoutLabel.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
        labelParams.topMargin = dp(22);
        labelParams.bottomMargin = dp(9);
        panel.addView(layoutLabel, labelParams);

        TextView columnsLabel = text("App grid columns", 15, Color.WHITE, true);
        panel.addView(columnsLabel);
        LinearLayout columns = new LinearLayout(this);
        columns.setGravity(Gravity.CENTER_VERTICAL);
        columns.setPadding(0, dp(10), 0, dp(4));
        int selected = getColumns();
        for (int count = 3; count <= 5; count++) {
            final int value = count;
            TextView option = text(count + " columns", 13, selected == count ? Color.WHITE : 0xCCFFFFFF, selected == count);
            option.setGravity(Gravity.CENTER);
            option.setPadding(dp(10), dp(11), dp(10), dp(11));
            GradientDrawable optionBg = new GradientDrawable();
            optionBg.setCornerRadius(dp(16));
            optionBg.setColor(selected == count ? 0x557DAED8 : 0x22FFFFFF);
            option.setBackground(optionBg);
            LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(0, -2, 1);
            optionParams.setMargins(dp(3), 0, dp(3), 0);
            columns.addView(option, optionParams);
            option.setOnClickListener(v -> {
                preferences.edit().putInt(KEY_COLUMNS, value).apply();
                dialog.dismiss();
                renderHome();
            });
        }
        panel.addView(columns);

        TextView effectsLabel = text("APPEARANCE", 10, 0xAFFFFFFF, true);
        effectsLabel.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams effectsParams = new LinearLayout.LayoutParams(-1, -2);
        effectsParams.topMargin = dp(23);
        effectsParams.bottomMargin = dp(9);
        panel.addView(effectsLabel, effectsParams);

        LinearLayout glassRow = new LinearLayout(this);
        glassRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout glassText = new LinearLayout(this);
        glassText.setOrientation(LinearLayout.VERTICAL);
        glassText.addView(text("Adaptive Glass", 15, Color.WHITE, true));
        glassText.addView(text("Wallpaper-tinted translucent surfaces", 11, 0xBFFFFFFF, false));
        glassRow.addView(glassText, new LinearLayout.LayoutParams(0, -2, 1));

        TextView toggle = text(reducedGlass ? "OFF" : "ON", 12, Color.WHITE, true);
        toggle.setGravity(Gravity.CENTER);
        toggle.setMinWidth(dp(58));
        toggle.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable toggleBg = new GradientDrawable();
        toggleBg.setCornerRadius(dp(20));
        toggleBg.setColor(reducedGlass ? 0x445F6874 : 0xFF648DB5);
        toggle.setBackground(toggleBg);
        glassRow.addView(toggle);
        glassRow.setPadding(0, dp(7), 0, dp(7));
        glassRow.setOnClickListener(v -> {
            reducedGlass = !reducedGlass;
            preferences.edit().putBoolean(KEY_REDUCED_GLASS, reducedGlass).apply();
            toggle.setText(reducedGlass ? "OFF" : "ON");
            toggleBg.setColor(reducedGlass ? 0x445F6874 : 0xFF648DB5);
            toggle.setBackground(toggleBg);
            // Update only the existing glass surfaces; do not rebuild the launcher hierarchy.
            for (GlassSurface surface : glassSurfaces) surface.invalidate();
        });
        panel.addView(glassRow);

        TextView note = text("Changes are saved automatically.", 11, 0x99FFFFFF, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(17);
        panel.addView(note, noteParams);

        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.dimAmount = 0.38f;
            window.setAttributes(attrs);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(Math.min(getResources().getDisplayMetrics().widthPixels - dp(36), dp(420)), -2);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (!batteryReceiverRegistered) {
            registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            batteryReceiverRegistered = true;
        }
    }

    @Override protected void onPause() {
        if (batteryReceiverRegistered) {
            unregisterReceiver(batteryReceiver);
            batteryReceiverRegistered = false;
        }
        super.onPause();
    }

    private void updateBatteryWidget(Intent battery) {
        if (battery == null || batteryPercent == null || batteryStatus == null || batteryGlyph == null) return;
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) return;
        int percent = Math.max(0, Math.min(100, Math.round(level * 100f / scale)));
        int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        int temperature = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        batteryPercent.setText(percent + "%");
        String state = status == BatteryManager.BATTERY_STATUS_FULL ? "Fully charged"
                : charging ? "Charging" : "On battery";
        if (temperature >= 0) state += "  •  " + String.format(java.util.Locale.getDefault(), "%.1f°C", temperature / 10f);
        batteryStatus.setText(state);
        batteryGlyph.setBattery(percent, charging);
    }

    private class BatteryGlyph extends View {
        private final Paint batteryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int percent = 100;
        private boolean charging = false;
        BatteryGlyph() { super(MainActivity.this); }
        void setBattery(int value, boolean isCharging) {
            percent = value;
            charging = isCharging;
            invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float h = getHeight();
            float bodyRight = getWidth() - dp(5);
            float top = dp(3), bottom = h - dp(3);
            batteryPaint.setStyle(Paint.Style.STROKE);
            batteryPaint.setStrokeWidth(dp(1.7f));
            batteryPaint.setColor(0xCCFFFFFF);
            RectF body = new RectF(dp(2), top, bodyRight, bottom);
            canvas.drawRoundRect(body, dp(5), dp(5), batteryPaint);
            batteryPaint.setStyle(Paint.Style.FILL);
            batteryPaint.setColor(0xCCFFFFFF);
            canvas.drawRoundRect(new RectF(bodyRight + dp(1), h * 0.36f, getWidth() - dp(1), h * 0.64f), dp(2), dp(2), batteryPaint);
            float inset = dp(3);
            float available = body.width() - inset * 2;
            int fillColor = percent <= 20 ? 0xFFFF6B6B : (charging ? 0xFF75D69A : 0xFFFFFFFF);
            batteryPaint.setColor(fillColor);
            float fillRight = body.left + inset + available * percent / 100f;
            if (fillRight > body.left + inset) {
                canvas.drawRoundRect(new RectF(body.left + inset, top + inset, fillRight, bottom - inset), dp(2), dp(2), batteryPaint);
            }
        }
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

    private class GlassSurface extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final RectF innerBounds = new RectF();
        private final Path highlightPath = new Path();

        GlassSurface() {
            super(MainActivity.this);
            setWillNotDraw(false);
            setClipToPadding(false);
            glassSurfaces.add(this);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) return;

            bounds.set(0, 0, width, height);
            float radius = dp(25);
            float inset = dp(1.4f);

            // Base: wallpaper-derived translucent colour, kept as one inexpensive layer.
            int alpha = reducedGlass ? 24 : 88;
            int base = Color.argb(alpha, Color.red(wallpaperTint), Color.green(wallpaperTint), Color.blue(wallpaperTint));
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(0, 0, width * 0.82f, height,
                    new int[]{base, reducedGlass ? 0x12FFFFFF : 0x2AFFFFFF,
                            reducedGlass ? 0x08FFFFFF : 0x18FFFFFF},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setShader(null);

            if (!reducedGlass) {
                // Soft lower-edge shading suggests material thickness.
                paint.setShader(new LinearGradient(0, height * 0.48f, 0, height,
                        new int[]{0x00091424, 0x18091424, 0x42091424},
                        null, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(bounds, radius, radius, paint);
                paint.setShader(null);

                // Broad low-opacity specular bloom: lighting illusion, not live refraction.
                paint.setShader(new android.graphics.RadialGradient(
                        width * 0.22f, height * 0.08f, Math.max(width * 0.72f, height * 1.8f),
                        new int[]{0x24FFFFFF, 0x0DFFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(bounds, radius, radius, paint);
                paint.setShader(null);
            }

            // Outer rim and inner bevel make the surface feel curved rather than flat.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(reducedGlass ? 0x30FFFFFF : 0x70FFFFFF);
            canvas.drawRoundRect(bounds, radius, radius, paint);

            if (!reducedGlass) {
                innerBounds.set(inset + dp(1), inset + dp(1),
                        width - inset - dp(1), height - inset - dp(1));
                paint.setStrokeWidth(dp(0.7f));
                paint.setColor(0x22FFFFFF);
                canvas.drawRoundRect(innerBounds, Math.max(0, radius - dp(2)), Math.max(0, radius - dp(2)), paint);

                // Curved upper reflection suggests a convex optical surface.
                highlightPath.reset();
                highlightPath.moveTo(dp(18), dp(7));
                highlightPath.cubicTo(width * 0.28f, dp(1), width * 0.72f, dp(1), width - dp(18), dp(7));
                paint.setStrokeWidth(dp(1.2f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0x48FFFFFF);
                canvas.drawPath(highlightPath, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setShader(new LinearGradient(0, 0, width * 0.9f, Math.min(height, dp(42)),
                    new int[]{reducedGlass ? 0x10FFFFFF : 0x30FFFFFF, 0x00FFFFFF},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(new RectF(inset, inset, width - inset,
                    Math.min(height - inset, dp(38))), radius, radius, paint);
            paint.setShader(null);
        }
    }
}
