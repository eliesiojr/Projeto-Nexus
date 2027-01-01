package dev.nexusstorage.core;

import java.util.List;
import java.util.Optional;

/** A route is ordered from controller to device. Shared segments occur once per route. */
public final class Network {
    private Network() {}

    /** One DATA input. The output count never multiplies incoming capacity. */
    public enum SwitchModel {
        DATA(5, 512);

        public final int outputs;
        public final int limit;

        SwitchModel(int outputs, int limit) {
            this.outputs = outputs;
            this.limit = limit;
        }

        /** Each value is the load on one attached output, including idle branches. */
        public Segment distribution(int inputCapacity, List<Integer> loads) {
            if (inputCapacity < 1 || inputCapacity > 512 || loads.size() > outputs
                    || loads.stream().anyMatch(n -> n < 0 || n > 512))
                throw new IllegalArgumentException("Invalid DATA input or outputs");
            return new Segment(name(), Math.min(inputCapacity, limit),
                    loads.stream().mapToInt(Integer::intValue).sum());
        }
    }

    public record Segment(String name, int capacity, int used) {
        public Segment {
            if (name == null || name.isBlank() || capacity <= 0 || used < 0 || used > capacity)
                throw new IllegalArgumentException("Invalid segment");
        }
        int free() { return capacity - used; }
    }

    public record Decision(int margin, int afterRequest, Optional<String> firstBlocker) {
        public boolean accepted() { return firstBlocker.isEmpty(); }
    }

    public static Decision evaluate(List<Segment> route, int cost) {
        if (route.isEmpty() || cost <= 0) throw new IllegalArgumentException();
        int margin = route.stream().mapToInt(Segment::free).min().orElseThrow();
        var first = route.stream().filter(s -> s.free() < cost).map(Segment::name).findFirst();
        return new Decision(margin, margin - cost, first);
    }

    public static int local(int cpu, List<Integer> ports) {
        if (cpu < 1 || cpu > 2048 || ports.stream().anyMatch(p -> p < 1 || p > 512))
            throw new IllegalArgumentException();
        return (int) Math.min(cpu, ports.stream().mapToLong(Integer::longValue).sum());
    }

    /** Caller supplies each distinct member once, never downstream switches. */
    public static int cluster(List<Integer> members) {
        if (members.isEmpty() || members.size() > ClusterLinks.PORTS || members.stream().anyMatch(n -> n < 0 || n > 2048))
            throw new IllegalArgumentException();
        return members.stream().mapToInt(Integer::intValue).sum();
    }
}
