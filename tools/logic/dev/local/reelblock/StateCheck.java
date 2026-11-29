package dev.local.reelblock;

// Self-check for the parts of State that decide what the home screen says: which milestones are passed,
// which goal comes next, and where a progress bar starts and ends. These are pure functions, so this runs
// on a plain JVM against out/classes, with no Android and no Robolectric. Run it with tools/check_logic.sh.
public class StateCheck {
    private static int checks;

    private static void eq(long got, long want, String what) {
        checks++;
        if (got != want) throw new AssertionError(what + ": got " + got + ", wanted " + want);
    }

    // The bar fills from the last goal passed to the next one, which is what MainActivity.goal() does.
    private static int bar(int[] goals, int now, int max) {
        int next = State.nextGoal(goals, now), last = State.lastGoal(goals, now);
        return next == 0 ? max : (int) ((long) (now - last) * max / (next - last));
    }

    public static void main(String[] a) {
        int[] M = State.MILESTONES, G = State.STREAK_GOALS;
        eq(M.length, 6, "six milestones");
        eq(M[0], 1, "the first milestone is one Reel");
        eq(M[M.length - 1], 1000, "the last milestone is a thousand");

        // level() counts the milestones the all-time count has passed.
        eq(State.level(0), 0, "nothing closed, nothing passed");
        eq(State.level(1), 1, "the first Reel passes the first milestone");
        eq(State.level(9), 1, "nine Reels is still one milestone");
        eq(State.level(10), 2, "ten Reels passes the second");
        eq(State.level(999), 5, "999 passes five");
        eq(State.level(1000), 6, "a thousand passes all six");
        eq(State.level(99999), 6, "there is no seventh milestone");

        // nextGoal / lastGoal bracket the current value.
        eq(State.nextGoal(M, 0), 1, "next goal from zero");
        eq(State.nextGoal(M, 1), 10, "a goal reached exactly is behind you");
        eq(State.nextGoal(M, 112), 500, "next goal from 112");
        eq(State.nextGoal(M, 1000), 0, "no goal is left after the last one");
        eq(State.lastGoal(M, 0), 0, "no goal is behind zero");
        eq(State.lastGoal(M, 112), 100, "last goal behind 112");
        eq(State.lastGoal(M, 1000), 1000, "the last goal is behind you once reached");

        // The bar: empty on a goal just passed, full when every goal is passed, never outside 0..max.
        eq(bar(M, 0, 1000), 0, "empty at zero");
        eq(bar(M, 100, 1000), 0, "empty again right after a milestone");
        eq(bar(M, 300, 1000), 500, "halfway from 100 to 500");
        eq(bar(M, 499, 1000), 997, "almost at 500");
        eq(bar(M, 1000, 1000), 1000, "full when every milestone is passed");
        eq(bar(M, 50000, 1000), 1000, "still full, never over");

        // Streak goals work the same way, in days.
        eq(G[0], 3, "the first streak goal is three days");
        eq(State.nextGoal(G, 12), 14, "next streak goal from twelve days");
        eq(State.lastGoal(G, 12), 7, "last streak goal behind twelve days");
        eq(bar(G, 7, 1000), 0, "empty on the day a streak goal is reached");
        eq(bar(G, 12, 1000), 714, "five of seven days from 7 to 14");
        eq(bar(G, 365, 1000), 1000, "full at the last streak goal");

        // "Time saved" is the week count times a fixed number of seconds, shown in whole minutes.
        eq(State.SECONDS_PER_REEL, 30, "the estimate is 30 seconds per Reel");
        eq(22 * State.SECONDS_PER_REEL / 60, 11, "22 Reels is about 11 minutes");
        eq(0 * State.SECONDS_PER_REEL / 60, 0, "no Reels is no minutes");

        System.out.println(checks + " checks on State: all pass");
    }
}
