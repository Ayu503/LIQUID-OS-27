package com.ayush.liquidos27;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * LIQUID OS 27 - first lightweight launcher prototype.
 * The glass treatment is a wallpaper-backed visual approximation. Android 9
 * does not expose a universal, low-cost API for true live backdrop refraction.
 */
public class MainActivity extends Activity {
    private int textPrimary = Color.WHITE;
    private int textSecondary = 0xD9FFFFFF;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(0x220D1420);
        getWindow().getDecorView().setSystemUiVisibility(0);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0x220A1522);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setPadding(dp(20), dp(30), dp(20), dp(24));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        TextView eyebrow = label("LIQUID OS 27", 12, textSecondary, true);
        eyebrow.setLetterSpacing(0.18f);
        page.addView(eyebrow);

        TextView clock = label(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()), 58, textPrimary, false);
        clock.setPadding(0, dp(3), 0, 0);
        page.addView(clock);

        TextView date = label(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()), 15, textSecondary, false);
        page.addView(date);

        GlassCard widget = new GlassCard(this);
        widget.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout widgetContent = new LinearLayout(this);
        widgetContent.setOrientation(LinearLayout.VERTICAL);
        TextView widgetTitle = label("TODAY", 11, textSecondary, true);
        widgetTitle.setLetterSpacing(0.12f);
        TextView widgetBody = label("A little more space.
A little less noise.", 19, textPrimary, false);
        widgetBody.setPadding(0, dp(8), 0, 0);
        widgetContent.addView(widgetTitle);
        widgetContent.addView(widgetBody);
        widget.addView(widgetContent);
        LinearLayout.LayoutParams widgetParams = new LinearLayout.LayoutParams(-1, -2);
        widgetParams.topMargin = dp(24);
        page.addView(widget, widgetParams);

        TextView appsTitle = label("Your apps", 17, textPrimary, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(28);
        titleParams.bottomMargin = dp(12);
        page.addView(appsTitle, titleParams);

        GridLayout appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        addLaunchableApps(appGrid);
        page.addView(appGrid, new LinearLayout.LayoutParams(-1, -2));

        GlassCard dock = new GlassCard(this);
        dock.setPadding(dp(10), dp(12), dp(10), dp(12));
        TextView dockText = label("PHONE     MESSAGES     CAMERA     APPS", 12, textPrimary, true);
        dockText.setGravity(Gravity.CENTER);
        dock.addView(dockText);
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(-1, dp(58));
        dockParams.topMargin = dp(24);
        page.addView(dock, dockParams);

        scroll.addView(page);
        root.addView(scroll);
        setContentView(root);
    }

    private void addLaunchableApps(GridLayout grid) {
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, (a, b) -> String.valueOf(a.loadLabel(getPackageManager()))
                .compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager()))));

        int count = Math.min(apps.size(), 12);
        for (int i = 0; i < count; i++) {
            ResolveInfo info = apps.get(i);
            TextView item = new TextView(this);
            item.setText(info.loadLabel(getPackageManager()));
            item.setTextColor(textPrimary);
            item.setTextSize(11);
            item.setGravity(Gravity.CENTER);
            item.setMaxLines(2);
            item.setCompoundDrawablePadding(dp(7));
            Drawable icon = info.loadIcon(getPackageManager());
            icon.setBounds(0, 0, dp(42), dp(42));
            item.setCompoundDrawables(null, icon, null, null);
            item.setPadding(dp(3), dp(9), dp(3), dp(12));
            item.setOnClickListener(v -> {
                Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
                if (launch != null) startActivity(launch);
            });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(88);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(item, params);
        }
    }

    private TextView label(String value, float size, int color, boolean medium) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (medium) view.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        else view.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
        return view;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Lightweight glass surface: layered translucent tint, gradient and edge highlight. */
    private class GlassCard extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();

        GlassCard(Activity activity) {
            super(activity);
            setWillNotDraw(false);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            bounds.set(0, 0, getWidth(), getHeight());
            float radius = dp(25);
            paint.setShader(new LinearGradient(0, 0, getWidth(), getHeight(),
                    new int[]{0x55FFFFFF, 0x20DDEEFF, 0x32FFFFFF},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(0x66FFFFFF);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
