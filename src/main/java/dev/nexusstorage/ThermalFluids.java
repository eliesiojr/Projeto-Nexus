package dev.nexusstorage;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.registries.*;

final class ThermalFluids {
    static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES,Nexus.ID);
    static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(Registries.FLUID,Nexus.ID);
    static final List<Liquid> ALL=new ArrayList<>();
    static final Liquid PURE=new Liquid("demin_water",0xff62bcf7);
    static final Liquid PG=new Liquid("pg_concentrate",0xffdf9e47);
    static final Liquid MIX=new Liquid("coolant",0xff29c7a6);
    static final class Liquid {
        final String id;
        final int color;
        final Supplier<FluidType> type;
        final Supplier<BaseFlowingFluid.Source> source;
        final Supplier<BaseFlowingFluid.Flowing> flowing;
        final Supplier<LiquidBlock> block;
        final Supplier<BucketItem> bucket;
        Liquid(String name,int tint){
            id=name;color=tint;
            type=TYPES.register(id,()->new FluidType(FluidType.Properties.create().descriptionId("fluid.nexus."+id)));
            source=FLUIDS.register(id,()->new BaseFlowingFluid.Source(properties()));
            flowing=FLUIDS.register("flowing_"+id,()->new BaseFlowingFluid.Flowing(properties()));
            block=Nexus.BLOCKS.register(id,()->new LiquidBlock(source.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable()));
            bucket=Nexus.ITEMS.register(id,()->new BucketItem(source.get(),new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
            ALL.add(this);
        }
        BaseFlowingFluid.Properties properties(){
            return new BaseFlowingFluid.Properties(type,source,flowing).block(block).bucket(bucket).tickRate(5);
        }
    }
    static void register(IEventBus bus){TYPES.register(bus);FLUIDS.register(bus);}
}
