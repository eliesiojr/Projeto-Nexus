package dev.nexusstorage.core;

/** Virtual item bytes. Real serialized size must be limited separately by the adapter. */
public record DiskPolicy(long capacity, int maxTypes, long bytesPerType) {
    public DiskPolicy {
        if (capacity < 1 || maxTypes < 1 || bytesPerType < 1) throw new IllegalArgumentException();
    }

    public long used(int types, long units) {
        if (types < 0 || types > maxTypes || units < types || (types == 0 && units != 0))
            throw new IllegalArgumentException("Invalid item counts");
        long payload = units / 8 + (units % 8 == 0 ? 0 : 1);
        return Math.addExact(Math.multiplyExact(types, bytesPerType), payload);
    }

    public static DiskPolicy tier(int level) {
        if (level < 0 || level > 9) throw new IllegalArgumentException("Unknown SSD");
        long bytes = 1024L << (2 * level);
        int types = bytes >= (16L << 20) ? 255 : bytes >= (256L << 10) ? 127 : 63;
        long overhead = level < 2 ? bytes / 128 : 128L << (level - 2);
        return new DiskPolicy(bytes, types, overhead);
    }

    public static int baseCores(int level) {
        tier(level);
        int cores = 1;
        for (int i = 0; i < level; i++) cores *= 3;
        return cores;
    }
}
