package dev.nexusstorage;

import dev.nexusstorage.core.Pg25Loop;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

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

    // The world adapter must supply the explicitly connected makeup tank, never a legacy tank by default.
    Pg25Loop.Result advance(Pg25Loop.Limits limits, FluidTank makeup, boolean returnConnected,
                            boolean enabled, int fePerMb) {
        if (fePerMb <= 0) throw new IllegalArgumentException("Invalid cooling energy cost");
        int freshAvailable = makeup != null && makeup.getFluid().getFluid() == ThermalFluids.MIX.source.get()
                ? makeup.drain(Integer.MAX_VALUE, FluidAction.SIMULATE).getAmount() : 0;
        int available = host.power.getEnergyStored() / fePerMb;
        // Quote first so return backpressure and tank space determine the actual compressor share.
        var quoted = Pg25Loop.step(state, limits, freshAvailable, returnConnected, enabled);
        int compressor = Math.min(available, quoted.compressed());
        int radiator = Math.min(available - compressor, limits.radiator());
        var budgeted = new Pg25Loop.Limits(limits.tankCapacity(), limits.circulation(), radiator, compressor);
        var result = Pg25Loop.step(state, budgeted, freshAvailable, returnConnected, enabled);
        if (result.freshAccepted() > 0) makeup.drain(result.freshAccepted(), FluidAction.EXECUTE);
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
