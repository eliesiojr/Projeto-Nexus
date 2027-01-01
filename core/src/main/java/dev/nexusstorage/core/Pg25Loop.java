package dev.nexusstorage.core;

/** Inventory accounting for one circuit. The world adapter supplies validated flow limits. */
public final class Pg25Loop {
    private Pg25Loop() {}

    public record State(int hot, int warm, int cold, int lossRemainder) {
        public State {
            if (hot < 0 || warm < 0 || cold < 0 || lossRemainder < 0 || lossRemainder >= 5)
                throw new IllegalArgumentException("Invalid coolant state");
        }
    }

    public record Limits(int tankCapacity, int circulation, int radiator, int compressor) {
        public Limits {
            if (tankCapacity <= 0 || circulation < 0 || radiator < 0 || compressor < 0)
                throw new IllegalArgumentException("Invalid coolant limits");
        }
    }

    public record Result(State state, int circulated, int lost, int freshAccepted,
                         int radiated, int compressed) {}

    /**
     * Processes existing warm fluid before the radiator adds newly cooled fluid.
     * Circulation still needs a valid return path even if the tanks have space.
     * Transfers conserve fluid except for the explicit loss on actual circulation.
     */
    public static Result step(State state, Limits limits, int freshAvailable, boolean closed, boolean enabled) {
        int capacity = limits.tankCapacity();
        if (state.hot() > capacity || state.warm() > capacity || state.cold() > capacity || freshAvailable < 0)
            throw new IllegalArgumentException("Coolant exceeds capacity");
        if (!enabled) return new Result(state, 0, 0, 0, 0, 0);

        int maximum = closed ? Math.min(state.cold(), limits.circulation()) : 0;
        int circulated = fitReturn(maximum, capacity - state.hot(), state.lossRemainder());
        long lossUnits = 2L * circulated + state.lossRemainder();
        int lost = (int) (lossUnits / 5);
        int hot = state.hot() + (circulated - lost);
        int cold = state.cold() - circulated;

        int compressed = Math.min(limits.compressor(), Math.min(state.warm(), capacity - cold));
        cold += compressed;
        int warm = state.warm() - compressed;

        int radiated = Math.min(limits.radiator(), Math.min(hot, capacity - warm));
        hot -= radiated;
        warm += radiated;

        int accepted = Math.min(freshAvailable, capacity - warm);
        warm += accepted;
        return new Result(new State(hot, warm, cold, (int) (lossUnits % 5)),
                circulated, lost, accepted, radiated, compressed);
    }

    /** Find the largest shipment whose recovered fluid fits in the return tank. */
    private static int fitReturn(int maximum, int room, int remainder) {
        int low = 0;
        int high = maximum;
        while (low < high) {
            int candidate = (int) ((1L + low + high) / 2);
            long recovered = candidate - (2L * candidate + remainder) / 5;
            if (recovered <= room) low = candidate;
            else high = candidate - 1;
        }
        return low;
    }
}
