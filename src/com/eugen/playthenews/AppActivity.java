package com.eugen.playthenews;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import java.util.Locale;

/** Shared bilingual UI, enlarged typography and persistent day/night preference. */
public abstract class AppActivity extends Activity {
    static boolean day(Context c) { return c.getSharedPreferences("appearance", 0).getBoolean("day", false); }
    @Override protected void attachBaseContext(Context base) {
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag(AppLanguage.code(base)));
        config.fontScale *= 1.25f;
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (day(base) ? Configuration.UI_MODE_NIGHT_NO : Configuration.UI_MODE_NIGHT_YES);
        super.attachBaseContext(base.createConfigurationContext(config));
    }
    @Override protected void onCreate(Bundle state) {
        setTheme(day(this) ? R.style.PlayerDayTheme : R.style.PlayerTheme);
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(day(this)
                ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
    }
    protected int color(int res) { return getResources().getColor(res); }

    protected String bulletinTimes(Resolver.Episode episode) {
        if (episode == null) return "";
        String since = episode.publishedAt > 0 ? age(episode.publishedAt, true) : "";
        if (episode.durationMs <= 0) return since;
        String runtime = formatTime(episode.durationMs);
        return since.isEmpty() ? runtime : since + " · " + runtime;
    }

    protected String age(long time) {
        return age(time, false);
    }

    private String age(long time, boolean compact) {
        long minutes = (System.currentTimeMillis() - time) / 60000;
        if (minutes < 1) return getString(R.string.just_now);
        if (minutes < 60) return compact ? minutes + "m" : getString(R.string.minutes_ago, minutes);
        long hours = minutes / 60;
        if (hours < 24) return compact ? hours + "h" : getString(R.string.hours_ago, hours);
        long days = hours / 24;
        return compact ? days + "d" : getString(R.string.days_ago, days);
    }

    protected static String formatTime(long ms) {
        long total = ms / 1000;
        long h = total / 3600, m = (total % 3600) / 60, s = total % 60;
        return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(Locale.ROOT, "%d:%02d", m, s);
    }
}
