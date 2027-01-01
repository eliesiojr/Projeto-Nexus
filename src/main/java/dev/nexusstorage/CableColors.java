package dev.nexusstorage;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid=Nexus.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class CableColors {
    @SubscribeEvent public static void decorate(net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent event){
        event.register(Guide.item("encoded_pattern"),(g,font,stack,x,y)->{
            PatternModel.draw(g,stack,x,y);return false;
        });
    }
    @SubscribeEvent public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){
        event.<TerminalMenu,TerminalScreen>register(Nexus.TERMINAL.get(),TerminalScreen::new);
        event.register(Nexus.THERMAL.get(),ThermalScreen::new);
        event.<ViewerMenu,ViewerScreen>register(Nexus.VIEWER.get(),ViewerScreen::new);
    }
    @SubscribeEvent public static void register(RegisterColorHandlersEvent.Block event){
        for(var b:Nexus.DEVICES.values())if(b.get() instanceof Cable)
            event.register((s,level,pos,index)->level!=null && pos!=null &&
                level.getBlockEntity(pos) instanceof Device device ? device.paint : -1,b.get());
    }
}
