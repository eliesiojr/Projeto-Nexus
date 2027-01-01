package dev.nexusstorage.core;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import static java.util.Objects.requireNonNull;

/**
 * In-memory model for one authoritative writer. No persistence or external inventories.
 * Variant is an opaque, exact key, not merely a Minecraft registry name.
 */
public final class Ledger {
    public record Move(UUID id, UUID source, UUID target, String variant, long units) {
        public Move {
            requireNonNull(id);
            requireNonNull(source);
            requireNonNull(target);
            if (source.equals(target) || variant == null || variant.isBlank() || units < 1)
                throw new IllegalArgumentException();
        }
    }

    public enum Status { RESERVED, COMPLETED, CANCELLED }
    private record Operation(Move move, Status status) {}

    private static final class Disk {
        final DiskPolicy policy;
        final Map<String, Long> stock;
        final Map<String, Long> held = new HashMap<>();
        final Map<String, Long> incoming = new HashMap<>();

        Disk(DiskPolicy policy, Map<String, Long> initial) {
            this.policy = requireNonNull(policy);
            stock = new HashMap<>(Map.copyOf(initial));
            stock.forEach((key, amount) -> {
                if (key.isBlank() || amount <= 0) throw new IllegalArgumentException();
            });
            checkCapacity(stock);
        }

        void checkCapacity(Map<String, Long> projected) {
            long total = projected.values().stream().reduce(0L, Math::addExact);
            if (projected.size() > policy.maxTypes() || policy.used(projected.size(), total) > policy.capacity())
                throw new IllegalStateException("Disk full");
        }
    }

    private final Map<UUID, Disk> disks = new HashMap<>();
    private final Map<UUID, Operation> operations = new HashMap<>();

    public synchronized void register(UUID disk, DiskPolicy policy, Map<String, Long> initial) {
        if (disks.putIfAbsent(requireNonNull(disk), new Disk(policy, initial)) != null)
            throw new IllegalStateException("Duplicate disk");
    }

    private Disk disk(UUID id) {
        var disk = disks.get(id);
        if (disk == null) throw new IllegalArgumentException("Unknown disk");
        return disk;
    }

    public synchronized long balance(UUID id, String key) {
        return disk(id).stock.getOrDefault(key, 0L);
    }

    public synchronized long available(UUID id, String key) {
        return balance(id, key) - disk(id).held.getOrDefault(key, 0L);
    }

    private static void change(Map<String, Long> data, String key, long delta) {
        long next = Math.addExact(data.getOrDefault(key, 0L), delta);
        if (next < 0) throw new IllegalStateException("Negative balance");
        if (next == 0) data.remove(key);
        else data.put(key, next);
    }

    public synchronized Status reserve(Move m) {
        Operation known = operations.get(m.id());
        if (known != null) {
            if (!known.move.equals(m)) throw new IllegalArgumentException("Request ID reused");
            return known.status;
        }
        Disk from = disk(m.source()), to = disk(m.target());
        if (available(m.source(), m.variant()) < m.units()) throw new IllegalStateException("Insufficient stock");
        // Include every outstanding delivery before claiming the last type or byte.
        var projected = new HashMap<>(to.stock);
        to.incoming.forEach((k, v) -> change(projected, k, v));
        change(projected, m.variant(), m.units());
        to.checkCapacity(projected);
        change(from.held, m.variant(), m.units());
        change(to.incoming, m.variant(), m.units());
        operations.put(m.id(), new Operation(m, Status.RESERVED));
        return Status.RESERVED;
    }

    public synchronized Status finish(UUID id, boolean commit) {
        var op = operations.get(id);
        if (op == null) throw new IllegalArgumentException("Unknown operation");
        if (op.status != Status.RESERVED) return op.status;
        Move m = op.move;
        Disk from = disk(m.source()), to = disk(m.target());
        if (commit) {
            change(from.stock, m.variant(), -m.units());
            change(to.stock, m.variant(), m.units());
        }
        change(from.held, m.variant(), -m.units());
        change(to.incoming, m.variant(), -m.units());
        Status status = commit ? Status.COMPLETED : Status.CANCELLED;
        operations.put(id, new Operation(m, status));
        return status;
    }
}
