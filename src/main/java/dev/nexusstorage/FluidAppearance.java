package dev.nexusstorage;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.*;

@EventBusSubscriber(modid=Nexus.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class FluidAppearance {
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent event){
        for(var liquid:ThermalFluids.ALL)event.registerFluidType(new IClientFluidTypeExtensions(){
            public int getTintColor(){return liquid.color;}
            public ResourceLocation getStillTexture(){return ResourceLocation.withDefaultNamespace("block/water_still");}
            public ResourceLocation getFlowingTexture(){return ResourceLocation.withDefaultNamespace("block/water_flow");}
        },liquid.type.get());
    }
}
