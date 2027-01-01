package dev.nexusstorage;

import dev.nexusstorage.core.Pg25Loop;
import net.minecraft.nbt.CompoundTag;

/** Persistent controller state for the staged tower. Limits are supplied by the world adapter. */
final class Pg25Controller {
    private static final String KEY = "pg25Circuit";
    private final Device host;
    private Pg25Loop.State state = new Pg25Loop.State(0, 0, 0, 0);

    Pg25Controller(Device host) {
        this.host = host;
    }

    Pg25Loop.State state() {
        return state;
    }

    Pg25Loop.Result advance(Pg25Loop.Limits limits, int freshAvailable, boolean returnConnected,
                            boolean enabled, int fePerMb) {
        if (fePerMb <= 0) throw new IllegalArgumentException("Invalid cooling energy cost");
        int available = host.power.getEnergyStored() / fePerMb;
        // Quote first so return backpressure and tank space determine the actual compressor share.
        var quoted = Pg25Loop.step(state, limits, freshAvailable, returnConnected, enabled);
        int compressor = Math.min(available, quoted.compressed());
        int radiator = Math.min(available - compressor, limits.radiator());
        var budgeted = new Pg25Loop.Limits(limits.tankCapacity(), limits.circulation(), radiator, compressor);
        var result = Pg25Loop.step(state, budgeted, freshAvailable, returnConnected, enabled);
        int spent = (result.compressed() + result.radiated()) * fePerMb;
        if (spent > 0) host.spend(spent);
        if (!state.equals(result.state())) {
            state = result.state();
            host.setChanged();
        }
        return result;
    }

    void save(CompoundTag parent) {
        if (state.equals(new Pg25Loop.State(0, 0, 0, 0))) return;
        var tag = new CompoundTag();
        tag.putInt("hot", state.hot());
        tag.putInt("warm", state.warm());
        tag.putInt("cold", state.cold());
        tag.putInt("lossRemainder", state.lossRemainder());
        parent.put(KEY, tag);
    }

    void load(CompoundTag parent) {
        var tag = parent.getCompound(KEY);
        state = new Pg25Loop.State(tag.getInt("hot"), tag.getInt("warm"),
                tag.getInt("cold"), tag.getInt("lossRemainder"));
    }
}
