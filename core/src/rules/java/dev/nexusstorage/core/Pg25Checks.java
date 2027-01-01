package dev.nexusstorage.core;

final class Pg25Checks {
    static void run() {
        var stopped = new Pg25Loop.Limits(16_000, 0, 1_000, 1_000);
        var first = Pg25Loop.step(new Pg25Loop.State(1_000, 0, 0, 0), stopped, 0, true, true);
        check(first.state().equals(new Pg25Loop.State(0, 1_000, 0, 0)), "hot becomes warm only");
        var second = Pg25Loop.step(first.state(), stopped, 0, true, true);
        check(second.state().equals(new Pg25Loop.State(0, 0, 1_000, 0)), "warm becomes cold");

        var limits = new Pg25Loop.Limits(16_000, 15_750, 17_500, 17_500);
        var filled = new Pg25Loop.State(0, 15_750, 16_000, 0);
        var state = filled;
        for (int secondElapsed = 0; secondElapsed < 180; secondElapsed++) {
            var step = Pg25Loop.step(state, limits, 6_300, true, true);
            check(step.circulated() == 15_750 && step.lost() == 6_300, "four cluster flow");
            check(step.radiated() == 9_450 && step.compressed() == 15_750, "stage throughput");
            check(step.freshAccepted() == 6_300 && step.state().equals(filled), "steady inventory");
            state = step.state();
        }
        var open = Pg25Loop.step(state, limits, 0, false, true);
        check(open.circulated() == 0 && open.lost() == 0, "open path");
        check(Pg25Loop.step(state, limits, 1_000, true, false).state().equals(state), "off");

        var fullReturn = Pg25Loop.step(new Pg25Loop.State(15_999, 16_000, 5, 0),
                new Pg25Loop.Limits(16_000, 5, 0, 0), 1, true, true);
        check(fullReturn.circulated() == 1 && fullReturn.state().hot() == 16_000, "return backpressure");
        check(fullReturn.freshAccepted() == 0, "reject surplus makeup");

        var small = new Pg25Loop.Limits(10, 1, 0, 0);
        state = new Pg25Loop.State(0, 0, 5, 0);
        int losses = 0;
        for (int i = 0; i < 5; i++) {
            var step = Pg25Loop.step(state, small, 0, true, true);
            losses += step.lost();
            state = step.state();
        }
        check(losses == 2 && state.hot() == 3 && state.lossRemainder() == 0, "fractional loss");
        var fresh = Pg25Loop.step(new Pg25Loop.State(0, 0, 0, 0), stopped, 700, true, true);
        check(fresh.state().warm() == 700 && fresh.state().cold() == 0, "makeup enters warm");
        System.out.println("PG25_PASS sequence, 180s steady flow, open path, off, capacity and fractional loss");
    }

    private static void check(boolean condition, String scenario) {
        if (!condition) throw new AssertionError(scenario);
    }
}
