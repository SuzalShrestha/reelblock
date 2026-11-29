package dev.local.reelblock;

import android.app.Activity;
import android.app.Dialog;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Date;

// The app screen: first-run onboarding (Welcome.java), then home. Home, top to bottom: Pip and one main
// action, the streak, three numbers, the week in bars, the milestones, then the settings-like rows.
// Layouts: res/layout/{main,welcome}.xml. Views: Mascot, WeekChart, Confetti.
public class MainActivity extends Activity {
    static final String REPO = "https://github.com/SuzalShrestha/reelblock";
    static final String EXTRA_PAUSE = "pause"; // from the Quick Settings tile: ask "pause for how long?"
    private enum Hero { ON, PAUSED, OFF, STOPPED, CHANGED }

    private Welcome welcome;
    private Hero shown;
    private boolean firstRender;
    private long graceUntil;
    private Dialog dialog;
    private boolean announceCheck;
    // While this is in the future, Pip wears the celebrating face (a milestone was just passed).
    private long cheerUntil;
    private static final int[] BADGES = {R.id.badge_0, R.id.badge_1, R.id.badge_2, R.id.badge_3, R.id.badge_4, R.id.badge_5};
    private final Runnable rerender = this::render;
    private final Runnable checkDone = () -> { if (!isDestroyed()) render(); };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        // After a rotation or a theme change, stay on the same onboarding page.
        if (b != null && b.containsKey("page")) welcome = new Welcome(this, b.getInt("page"), b.getBoolean("fromHome"));
        // First run only: explain before asking. "Not now" (seen) and an already enabled service skip it.
        else if (!State.seen(this) && !State.consent(this) && !State.enabled(this)) welcome = new Welcome(this, 0, false);
        else showHome(b == null && wantsPause(getIntent()));
    }

    // The tile can open the app while it is already on screen.
    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (wantsPause(i)) showHome(true);
    }

    private static boolean wantsPause(Intent i) {
        boolean ask = i.getBooleanExtra(EXTRA_PAUSE, false);
        i.removeExtra(EXTRA_PAUSE); // once: a rotation must not ask again
        return ask;
    }

    void showHome(boolean askPause) {
        welcome = null;
        setContentView(R.layout.main);
        View scroll = findViewById(R.id.scroll);
        Ui.edgeToEdge(this, scroll, scroll);
        firstRender = true;
        shown = null;
        // Right after the app process starts, Android may still be binding the service. Do not call it
        // "stopped" during the first second: show no status rather than a wrong one.
        graceUntil = SystemClock.uptimeMillis() + 1000; // same clock as postDelayed, immune to clock changes
        ((Switch) findViewById(R.id.block_switch)).setOnCheckedChangeListener((v, on) -> {
            if (on == !State.paused(this)) return;
            if (on) { State.resume(this); render(); }
            else askPause();
        });
        findViewById(R.id.check_row).setOnClickListener(v -> {
            Check.forget();
            announceCheck = true; // said when the new result is on screen
            render();
        });
        findViewById(R.id.tile_row).setOnClickListener(v -> addTile());
        findViewById(R.id.help_row).setOnClickListener(v -> welcome(Welcome.SETUP));
        findViewById(R.id.see_row).setOnClickListener(v -> welcome(Welcome.DISCLOSURE));
        findViewById(R.id.code_row).setOnClickListener(v -> Ui.start(this, Ui.web(REPO)));
        View.OnClickListener share = v -> Ui.start(this, Intent.createChooser(
            new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText()),
            getString(R.string.share)));
        findViewById(R.id.share_row).setOnClickListener(share);
        findViewById(R.id.share_button).setOnClickListener(share);
        // Xiaomi only: without Autostart, the phone does not restart the service after it stops the app.
        // setPackage: only Xiaomi's own app may answer, never another app that copies the action.
        Intent autostart = new Intent("miui.intent.action.OP_AUTO_START").setPackage("com.miui.securitycenter");
        if (autostart.resolveActivity(getPackageManager()) != null) {
            findViewById(R.id.autostart_row).setVisibility(View.VISIBLE);
            findViewById(R.id.autostart_row).setOnClickListener(v -> Ui.start(this, autostart));
        }
        try {
            ((TextView) findViewById(R.id.version)).setText(getString(R.string.version,
                getPackageManager().getPackageInfo(getPackageName(), 0).versionName));
        } catch (Exception e) { findViewById(R.id.version).setVisibility(View.GONE); }
        State.prune(this);
        render();
        if (askPause && State.enabled(this) && !State.paused(this)) askPause();
    }

    // Turn on, Setup help, What it can see. Without consent, everything goes through the disclosure first.
    private void welcome(int page) {
        welcome = new Welcome(this, State.consent(this) ? page : Welcome.DISCLOSURE, true);
    }

    // A timed pause ends by itself, so a pause you forget does not turn the blocker off for good.
    // Back, a tap outside or Cancel keep blocking on.
    private void askPause() {
        if (dialog != null) dialog.dismiss();
        Dialog d = dialog = Ui.dialog(this, R.layout.dialog_pause);
        int[] ids = {R.id.pause_15, R.id.pause_60, R.id.pause_forever};
        int[] minutes = {15, 60, 0};
        for (int i = 0; i < ids.length; i++) {
            int m = minutes[i];
            d.findViewById(ids[i]).setOnClickListener(v -> { State.pause(this, m); d.dismiss(); });
        }
        d.findViewById(R.id.dialog_cancel).setOnClickListener(v -> d.cancel());
        d.setOnDismissListener(x -> render()); // No choice: the switch goes back on.
        d.show();
    }

    private void addTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            StatusBarManager sbm = getSystemService(StatusBarManager.class);
            if (sbm != null) {
                sbm.requestAddTileService(new ComponentName(this, QsTile.class), getString(R.string.tile_label),
                    Icon.createWithResource(this, R.drawable.ic_tile_brand), getMainExecutor(), r -> {
                        if (isFinishing()) return;
                        if (r == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) info(R.string.tile_row_title, R.string.tile_already);
                        // Errors (1000+: no status bar service, request in progress...): explain how to add it by hand.
                        else if (r >= 1000) info(R.string.tile_how_title, R.string.tile_how_body);
                    });
                return;
            }
        }
        info(R.string.tile_how_title, R.string.tile_how_body);
    }

    private void info(int title, int body) {
        if (dialog != null) dialog.dismiss();
        dialog = Ui.info(this, title, body);
    }

    @Override
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        if (welcome != null) {
            b.putInt("page", welcome.page());
            b.putBoolean("fromHome", welcome.fromHome);
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) dialog.dismiss();
        Check.unlisten(checkDone);
        super.onDestroy();
    }

    // Back. From Android 13 the system calls the registered callback instead of onBackPressed(), and from
    // targetSdk 36 predictive back is on, so onBackPressed() is never called. Both paths do the same thing:
    // inside the first run, go to the previous page; otherwise leave the app.
    private void back() {
        if (welcome != null && welcome.back()) return;
        finish();
    }

    @Override
    @SuppressWarnings("deprecation") // the path for Android 12 and older, which has no back callback
    public void onBackPressed() {
        back();
    }

    // Leave no Recents card. On Xiaomi/HyperOS, swiping the card away kills every process of the app
    // (SwipeUpClean), the blocker too, and Android then shows it as "Not working" until it is turned on again.
    @Override
    protected void onStop() {
        super.onStop();
        // Only our own task: if another app started us inside its task (no NEW_TASK), leave that task alone.
        if (!isChangingConfigurations()) { if (isTaskRoot()) finishAndRemoveTask(); else finish(); }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (welcome == null) render();
    }

    private void render() {
        View heroView = findViewById(R.id.hero);
        if (heroView == null) return;
        heroView.removeCallbacks(rerender);
        Check check = Check.run(this, checkDone);
        boolean paused = State.paused(this);
        long until = State.pausedUntil(this);
        Hero h = check.status == Check.OFF ? Hero.OFF
            : check.status == Check.STOPPED ? Hero.STOPPED
            : paused ? Hero.PAUSED
            : check.status == Check.CHANGED ? Hero.CHANGED : Hero.ON;
        if (firstRender) celebrate(); // sets cheerUntil, which the face below reads
        long wait = graceUntil - SystemClock.uptimeMillis();
        if (h == Hero.STOPPED && wait > 0) {
            // Say nothing yet (no red hero, no "Not running" line): look again when the grace ends.
            heroView.setVisibility(View.INVISIBLE);
            ((TextView) findViewById(R.id.check_body)).setText(null);
            heroView.postDelayed(rerender, wait);
            renderNumbers();
            renderStreak();
            renderMilestones();
            firstRender = false;
            return;
        }

        // The streak counts only while Reel Block really blocks. Anything else ends the run.
        if (h == Hero.ON || h == Hero.CHANGED) State.guard(this); else State.breakStreak(this);

        TextView title = findViewById(R.id.hero_title), body = findViewById(R.id.hero_body);
        TextView chip = findViewById(R.id.hero_chip);
        Mascot mascot = findViewById(R.id.hero_mascot);
        int bg, fg, chipBg, chipFg, face, blink, chipText;
        switch (h) {
            case ON: bg = R.color.hero_on_bg; fg = R.color.hero_on_fg; chipBg = R.color.hero_on_badge;
                chipFg = R.color.hero_on_badge_icon; face = R.drawable.mascot_on; blink = R.drawable.mascot_on_blink;
                chipText = R.string.chip_on;
                title.setText(R.string.hero_on_title);
                body.setText(check.status == Check.NO_INSTAGRAM ? R.string.hero_on_no_instagram : R.string.hero_on_body); break;
            case PAUSED: bg = R.color.hero_paused_bg; fg = R.color.hero_paused_fg; chipBg = R.color.hero_paused_badge;
                chipFg = R.color.hero_paused_badge_icon; face = R.drawable.mascot_paused; blink = 0;
                chipText = R.string.chip_paused;
                title.setText(R.string.hero_paused_title);
                body.setText(until > 0 ? getString(R.string.hero_paused_until,
                    DateFormat.getTimeFormat(this).format(new Date(until))) : getString(R.string.hero_paused_body));
                // Show "on" again when the pause ends while this screen is open.
                if (until > 0) heroView.postDelayed(rerender, until - System.currentTimeMillis() + 500);
                break;
            case OFF: bg = R.color.hero_off_bg; fg = R.color.hero_off_fg; chipBg = R.color.hero_off_badge;
                chipFg = R.color.hero_off_badge_icon; face = R.drawable.mascot_off; blink = 0;
                chipText = R.string.chip_off;
                title.setText(R.string.hero_off_title); body.setText(R.string.hero_off_body); break;
            case STOPPED: bg = R.color.hero_problem_bg; fg = R.color.hero_problem_fg; chipBg = R.color.hero_problem_badge;
                chipFg = R.color.hero_problem_badge_icon; face = R.drawable.mascot_alert; blink = 0;
                chipText = R.string.chip_problem;
                title.setText(R.string.hero_stopped_title); body.setText(R.string.hero_stopped_body); break;
            default: bg = R.color.hero_problem_bg; fg = R.color.hero_problem_fg; chipBg = R.color.hero_problem_badge;
                chipFg = R.color.hero_problem_badge_icon; face = R.drawable.mascot_alert; blink = 0;
                chipText = R.string.chip_problem;
                title.setText(R.string.hero_changed_title);
                body.setText(getString(R.string.hero_changed_body, check.instagramVersion));
        }
        // A milestone was just passed: Pip grins for a moment, then goes back to the state face.
        long cheer = cheerUntil - SystemClock.uptimeMillis();
        if (cheer > 0) {
            face = R.drawable.mascot_cheer;
            blink = 0;
            heroView.postDelayed(rerender, cheer);
        }
        Ui.tint(heroView, getColor(bg));
        if (heroView.getVisibility() != View.VISIBLE) Ui.enter(heroView, 0, getResources().getDimension(R.dimen.space_4));
        title.setTextColor(getColor(fg));
        body.setTextColor(getColor(fg));
        chip.setText(chipText);
        chip.setTextColor(getColor(chipFg));
        chip.setBackgroundTintList(getColorStateList(chipBg));
        Button action = findViewById(R.id.hero_action), action2 = findViewById(R.id.hero_action2);
        action2.setTextColor(getColor(fg));
        if (shown != null && shown != h) Ui.pop(mascot);
        mascot.setFace(face, blink);
        shown = h;

        // One main action per state.
        Switch sw = findViewById(R.id.block_switch);
        sw.setVisibility(h == Hero.ON || h == Hero.PAUSED ? View.VISIBLE : View.GONE);
        sw.setChecked(!paused);
        action.setVisibility(h == Hero.OFF || h == Hero.STOPPED || h == Hero.CHANGED ? View.VISIBLE : View.GONE);
        action2.setVisibility(h == Hero.CHANGED ? View.VISIBLE : View.GONE);
        if (h == Hero.OFF) { action.setText(R.string.turn_on); action.setOnClickListener(v -> welcome(Welcome.SETUP)); }
        if (h == Hero.STOPPED) {
            action.setText(R.string.fix_stopped);
            action.setOnClickListener(v -> Ui.start(this, new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        }
        if (h == Hero.CHANGED) {
            action.setText(R.string.get_update);
            action.setOnClickListener(v -> Ui.start(this, Ui.web(REPO + "/releases/latest")));
            action2.setText(R.string.report);
            action2.setOnClickListener(v -> Ui.start(this, Ui.web(REPO + "/issues/new?template=id-changed.md")));
        }

        renderNumbers();
        renderStreak();
        renderMilestones();
        TextView checkBody = findViewById(R.id.check_body);
        String v = check.instagramVersion;
        checkBody.setText(check.status == Check.OK ? getString(R.string.check_ok, v)
            : check.status == Check.OFF ? getString(R.string.check_off)
            : check.status == Check.STOPPED ? getString(R.string.check_stopped)
            : check.status == Check.CHANGED ? getString(R.string.check_changed, v)
            : check.status == Check.UNKNOWN ? getString(R.string.check_unknown, v)
            : check.status == Check.CHECKING ? getString(R.string.check_checking, v)
            : getString(R.string.check_no_instagram));
        if (announceCheck && !check.reading) {
            announceCheck = false;
            checkBody.announceForAccessibility(getString(R.string.check_done) + ". " + checkBody.getText());
        }
        boolean bad = h == Hero.STOPPED || h == Hero.CHANGED;
        ImageView checkIcon = findViewById(R.id.check_icon);
        checkIcon.setImageResource(bad ? R.drawable.ic_status_problem : R.drawable.ic_health);
        checkIcon.setBackgroundTintList(getColorStateList(bad ? R.color.error_container : R.color.secondary_container));
        checkIcon.setImageTintList(getColorStateList(bad ? R.color.on_error_container : R.color.on_secondary_container));
        if (firstRender) Ui.stagger(findViewById(R.id.streak_card), findViewById(R.id.stat_row),
            findViewById(R.id.week_card), findViewById(R.id.milestone_card));
        firstRender = false;
    }

    // Today, this week, and the time those Reels would have taken. The last one is an estimate from one
    // fixed number of seconds per Reel (State.SECONDS_PER_REEL); the week card says so under the bars.
    private void renderNumbers() {
        int[] week = State.week(this);
        int sum = 0;
        for (int n : week) sum += n;
        int total = State.total(this);
        boolean empty = total == 0;
        findViewById(R.id.stat_row).setVisibility(empty ? View.GONE : View.VISIBLE);
        findViewById(R.id.chart).setVisibility(empty ? View.GONE : View.VISIBLE);
        findViewById(R.id.week_more).setVisibility(empty ? View.GONE : View.VISIBLE);
        findViewById(R.id.empty).setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) return;
        tile(R.id.stat_today, R.string.stat_today, week[6], Ui::number);
        tile(R.id.stat_week, R.string.stat_week, sum, Ui::number);
        tile(R.id.stat_time, R.string.stat_time, sum * State.SECONDS_PER_REEL / 60, this::minutes);
        ((WeekChart) findViewById(R.id.chart)).setCounts(week, firstRender);
        ((TextView) findViewById(R.id.week_more)).setText(getString(R.string.total_count, Ui.number(total))
            + getString(R.string.stats_separator) + getString(R.string.week_estimate, State.SECONDS_PER_REEL));
    }

    private void tile(int valueId, int labelId, int value, java.util.function.IntFunction<String> fmt) {
        TextView t = findViewById(valueId);
        if (firstRender) Ui.countUp(t, value, fmt);
        else t.setText(fmt.apply(value));
        // TalkBack reads the whole tile as one thing: "12 min, Time saved".
        ((View) t.getParent()).setContentDescription(getString(R.string.stat_read, fmt.apply(value), getString(labelId)));
    }

    private String minutes(int m) {
        return m < 120 ? getString(R.string.time_min, Ui.number(m)) : getString(R.string.time_hr, Ui.number(m / 60));
    }

    // Days of blocking since the last pause, and how far that is to the next round number.
    private void renderStreak() {
        int days = State.streak(this);
        View card = findViewById(R.id.streak_card);
        card.setVisibility(days > 0 ? View.VISIBLE : View.GONE);
        if (days == 0) return;
        String label = getResources().getQuantityString(R.plurals.streak_label, days);
        ((TextView) findViewById(R.id.streak_days)).setText(Ui.number(days));
        ((TextView) findViewById(R.id.streak_label)).setText(label);
        card.setContentDescription(getString(R.string.streak_read, days, label));
        goal(R.id.streak_progress, R.id.streak_next, State.STREAK_GOALS, days, R.string.streak_top,
            g -> getString(R.string.streak_next, g - days, g));
    }

    // Six circles, filled up to the all-time count, and a bar to the next one.
    private void renderMilestones() {
        int total = State.total(this);
        for (int i = 0; i < BADGES.length; i++) {
            TextView b = findViewById(BADGES[i]);
            int step = State.MILESTONES[i];
            boolean earned = total >= step;
            b.setText(step >= 1000 ? getString(R.string.milestone_1k) : Ui.number(step));
            b.setBackgroundResource(earned ? R.drawable.bg_badge : R.drawable.bg_badge_locked);
            b.setBackgroundTintList(earned ? getColorStateList(R.color.badge_earned_bg) : null);
            b.setTextColor(getColor(earned ? R.color.badge_earned_fg : R.color.badge_locked_fg));
        }
        findViewById(R.id.milestone_card).setContentDescription(
            getString(R.string.milestone_read, State.level(total), State.MILESTONES.length));
        goal(R.id.milestone_progress, R.id.milestone_next, State.MILESTONES, total, R.string.milestone_all,
            g -> getResources().getQuantityString(R.plurals.milestone_next, g, Ui.number(g - total),
                g >= 1000 ? getString(R.string.milestone_1k) : Ui.number(g)));
    }

    // Shared by the streak bar and the milestone bar: fill from the last step passed to the next one.
    private void goal(int barId, int textId, int[] steps, int now, int doneText,
                      java.util.function.IntFunction<String> nextText) {
        ProgressBar bar = findViewById(barId);
        TextView text = findViewById(textId);
        int next = State.nextGoal(steps, now), last = State.lastGoal(steps, now);
        int max = getResources().getInteger(R.integer.progress_max);
        int to = next == 0 ? max : (int) ((long) (now - last) * max / (next - last));
        if (next == 0) text.setText(doneText); else text.setText(nextText.apply(next));
        if (firstRender) Ui.fill(bar, to); else bar.setProgress(to);
    }

    // One burst of paper the first time the screen opens after a milestone is passed.
    private void celebrate() {
        int level = State.level(State.total(this)), seen = State.seenLevel(this);
        if (level == seen) return;
        State.setSeenLevel(this, level);
        if (level < seen) return; // the data was cleared: remember the lower level, do not celebrate
        ((Confetti) findViewById(R.id.confetti)).burst();
        cheerUntil = SystemClock.uptimeMillis() + Ui.ms(this, R.integer.motion_extra_long4) * 2L;
        findViewById(R.id.hero).announceForAccessibility(
            getString(R.string.celebrate, Ui.number(State.MILESTONES[level - 1])));
    }

    private String shareText() {
        int n = State.total(this);
        return (n > 0 ? getString(R.string.share_some, n) : getString(R.string.share_none))
            + getString(R.string.share_body, REPO);
    }
}
