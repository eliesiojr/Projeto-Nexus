package dev.nexusstorage.core;

import java.util.function.IntPredicate;

/** Pure admission rules. The game adapter supplies measured headroom and ready lines. */
public final class Production {
    private Production() {}

    public enum Tier {
        BASIC(1,20), ADVANCED(2,16), ELITE(4,12), ULTIMATE(8,8), QUANTUM(16,6), SINGULARITY(32,4);

        public final int lines, ticks;
        Tier(int lines, int ticks) { this.lines = lines; this.ticks = ticks; }
        public double executionsPerSecond() { return 20.0 * lines / ticks; }
    }

    /** One instance per provider. A full token sends inputs for exactly one execution. */
    public static final class Provider {
        private final Tier tier;
        private int credits, next;
        public Provider(Tier tier) { this.tier = java.util.Objects.requireNonNull(tier); }

        public void tick() {
            // Keep fractional credits, but never bank an unlimited burst while idle.
            int increment = tier.lines * 4;
            credits = Math.min(increment + tier.ticks - 1, credits + increment);
        }

        /** Returns -1 when out of credit or when all destinations refuse the batch. */
        public int dispatch(int count, IntPredicate accept) {
            if (count < 0) throw new IllegalArgumentException();
            if (credits < tier.ticks) return -1;
            for (int i=0; i<count; i++) {
                int slot = next % count;
                next = (slot + 1) % count;
                if (accept.test(slot)) {
                    credits -= tier.ticks;
                    return slot;
                }
            }
            return -1;
        }
    }

    public enum Load { HEADROOM, STEADY, EXTERNAL_PRESSURE, NEXUS_OVER_BUDGET, CRITICAL }

    /** Call once per measurement window. No TPS sampling or world access in the core. */
    public static final class Budget {
        private final int ceiling;
        private int limit;
        public Budget() { this(64); }
        public Budget(int ceiling) {
            if (ceiling < 1) throw new IllegalArgumentException();
            this.ceiling = ceiling;
            this.limit = Math.min(32, ceiling);
        }
        public int limit() { return limit; }
        public int adjust(Load load) {
            limit = switch (load) {
                case HEADROOM -> (int)Math.min(ceiling, (long)limit + 4);
                case STEADY -> limit;
                case EXTERNAL_PRESSURE -> Math.max(1, limit - 2);
                case NEXUS_OVER_BUDGET -> Math.max(1, limit - 8);
                case CRITICAL -> 0;
            };
            return limit;
        }
    }
}
