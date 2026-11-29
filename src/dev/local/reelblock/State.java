package dev.local.reelblock;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import java.util.Map;
import java.util.TimeZone;

// Everything Reel Block stores, in two private preference files on this phone. Backup and device transfer
// copy none of it (res/xml/data_rules.xml). Nothing here touches the network: the app has no INTERNET permission.
//   settings: paused (until I turn it on), paused_until (timed pause end, wall clock), consent (disclosure agreed),
//             seen (first run shown; "Not now" does not bring it back), streak_start (the local day the
//             current unbroken run of blocking began; 0 = no run), seen_level (how many milestones were
//             already celebrated, so a milestone is celebrated once)
//   stats:    blocked (all-time count), d<day> (count per local day, last 30 days). No times of day, no history.
final class State {
    private State() {}

    // Milestones on the all-time count. Reaching one is celebrated once (Confetti).
    static final int[] MILESTONES = {1, 10, 50, 100, 500, 1000};
    // Streak goals, in days of blocking without a pause.
    static final int[] STREAK_GOALS = {3, 7, 14, 30, 100, 365};
    // One Reel is counted as this many seconds for the "time saved" tile. It is an estimate, and the app
    // says so ("about"). Nothing is measured: the app never knows how long you would have watched.
    static final int SECONDS_PER_REEL = 30;

    static SharedPreferences settings(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    static SharedPreferences stats(Context c) {
        return c.getSharedPreferences("stats", Context.MODE_PRIVATE);
    }

    // Read by ReelBlockService on each Instagram event. Same process, so a change applies at once.
    // Wall clock, not elapsedRealtime: a timed pause must also end after a restart.
    static boolean paused(Context c) {
        SharedPreferences p = settings(c);
        return p.getBoolean("paused", false) || System.currentTimeMillis() < p.getLong("paused_until", 0);
    }

    // The end of a timed pause, or 0 when blocking is on or paused until the user turns it on.
    static long pausedUntil(Context c) {
        SharedPreferences p = settings(c);
        long until = p.getLong("paused_until", 0);
        return !p.getBoolean("paused", false) && until > System.currentTimeMillis() ? until : 0;
    }

    // minutes <= 0: until the user turns blocking on again.
    static void pause(Context c, int minutes) {
        // A pause ends the streak: the number means "days of blocking since the last pause".
        SharedPreferences.Editor e = settings(c).edit().remove("paused").remove("paused_until").remove("streak_start");
        if (minutes <= 0) e.putBoolean("paused", true);
        else e.putLong("paused_until", System.currentTimeMillis() + minutes * 60_000L);
        e.apply();
    }

    static void resume(Context c) {
        settings(c).edit().remove("paused").remove("paused_until").apply();
    }

    // --- Streak -------------------------------------------------------------------------------------
    // The streak is the number of local days since blocking last started, counting today. It begins when
    // the app or the service first sees blocking running, and it ends on a pause or when blocking is off.
    // What it cannot see: if you turn the service off in Android settings and never open the app, the run
    // only ends the next time the app runs. The app checks the real state on every render, so the number
    // on screen is always checked against "is it blocking right now?".
    static void guard(Context c) {
        SharedPreferences p = settings(c);
        if (p.getLong("streak_start", 0) == 0) p.edit().putLong("streak_start", day(System.currentTimeMillis())).apply();
    }

    static void breakStreak(Context c) {
        if (settings(c).getLong("streak_start", 0) != 0) settings(c).edit().remove("streak_start").apply();
    }

    // Days of blocking, counting today. 0 when nothing is being blocked.
    static int streak(Context c) {
        long start = settings(c).getLong("streak_start", 0);
        if (start == 0) return 0;
        long days = day(System.currentTimeMillis()) - start + 1;
        // A clock moved backwards must not show a negative or a silly number.
        return days < 1 ? 1 : days > 36500 ? 36500 : (int) days;
    }

    // --- Milestones ----------------------------------------------------------------------------------
    // How many milestones the all-time count has passed.
    static int level(int total) {
        int n = 0;
        for (int m : MILESTONES) if (total >= m) n++;
        return n;
    }

    static int seenLevel(Context c) {
        return settings(c).getInt("seen_level", 0);
    }

    static void setSeenLevel(Context c, int level) {
        settings(c).edit().putInt("seen_level", level).apply();
    }

    // The next number in a list, or 0 when the last one is passed.
    static int nextGoal(int[] goals, int now) {
        for (int g : goals) if (now < g) return g;
        return 0;
    }

    // The one before it, so a progress bar can fill from goal to goal instead of always from zero.
    static int lastGoal(int[] goals, int now) {
        int last = 0;
        for (int g : goals) if (now >= g) last = g;
        return last;
    }

    static boolean consent(Context c) {
        return settings(c).getBoolean("consent", false);
    }

    static void setConsent(Context c) {
        settings(c).edit().putBoolean("consent", true).putBoolean("seen", true).apply();
    }

    static boolean seen(Context c) {
        return settings(c).getBoolean("seen", false);
    }

    static void setSeen(Context c) {
        settings(c).edit().putBoolean("seen", true).apply();
    }

    // Turned on in Android's Accessibility settings. Match whole entries ("pkg/service", split by ':');
    // contains() would also match "x.dev.local.reelblock/...".
    static boolean enabled(Context c) {
        String on = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (on != null) for (String s : on.split(":")) if (s.startsWith(c.getPackageName() + "/")) return true;
        return false;
    }

    // Actually running. Android lists only bound services here, so on Xiaomi a service that shows "On" in
    // Settings but was stopped ("Not working") is missing. The static flag covers the moment right after binding.
    static boolean running(Context c) {
        if (ReelBlockService.connected) return true;
        AccessibilityManager am = c.getSystemService(AccessibilityManager.class);
        if (am == null) return false;
        for (AccessibilityServiceInfo i : am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK))
            if (i.getResolveInfo() != null && c.getPackageName().equals(i.getResolveInfo().serviceInfo.packageName)) return true;
        return false;
    }

    // Days are local calendar days, counted from 1970-01-01.
    static long day(long millis) {
        return (millis + TimeZone.getDefault().getOffset(millis)) / 86_400_000L;
    }

    // Called by the service after each Back press. One small write, off the main thread (apply()).
    static void recordClose(Context c) {
        SharedPreferences p = stats(c);
        long now = System.currentTimeMillis();
        String key = "d" + day(now);
        boolean newDay = !p.contains(key);
        p.edit().putInt("blocked", p.getInt("blocked", 0) + 1).putInt(key, p.getInt(key, 0) + 1).apply();
        if (newDay) prune(c); // once a day: keep only 30 days, even if the app is never opened
    }

    static int total(Context c) {
        return stats(c).getInt("blocked", 0);
    }

    // Counts for the last 7 days, oldest first; the last entry is today.
    static int[] week(Context c) {
        SharedPreferences p = stats(c);
        long today = day(System.currentTimeMillis());
        int[] w = new int[7];
        for (int i = 0; i < 7; i++) w[i] = p.getInt("d" + (today - 6 + i), 0);
        return w;
    }

    // Keep 30 days of per-day counts, drop the rest.
    static void prune(Context c) {
        SharedPreferences p = stats(c);
        long oldest = day(System.currentTimeMillis()) - 29; // today and the 29 days before it
        SharedPreferences.Editor e = null;
        for (Map.Entry<String, ?> en : p.getAll().entrySet()) {
            String k = en.getKey();
            if (!k.matches("d\\d+") || Long.parseLong(k.substring(1)) >= oldest) continue;
            if (e == null) e = p.edit();
            e.remove(k);
        }
        if (e != null) e.apply();
    }
}
