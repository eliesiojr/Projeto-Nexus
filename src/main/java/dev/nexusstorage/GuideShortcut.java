package dev.nexusstorage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid=Nexus.ID,value=Dist.CLIENT)
public final class GuideShortcut {
    private static String target="";
    private static int held;
    @SubscribeEvent public static void interact(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event){
        if(!event.isUseItem()||event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
        var p=Minecraft.getInstance().player;
        if(p==null||!p.getMainHandItem().isEmpty()||Cabinet.aimedDoor(p)==null)return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TerminalAction(-1,0,"close_glass",0,""));
        event.setCanceled(true);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        if(mc.player==null || !mc.isWindowActive() ||
           GLFW.glfwGetKey(mc.getWindow().getWindow(),GLFW.GLFW_KEY_G)!=GLFW.GLFW_PRESS){
            held=0;target="";return;
        }
        ItemStack stack=ItemStack.EMPTY;
        if(mc.screen instanceof AbstractContainerScreen<?> inv){
            if(inv.getFocused() instanceof net.minecraft.client.gui.components.EditBox)return;
            var slot=inv.getSlotUnderMouse();
            if(slot!=null)stack=slot.getItem();
        }else if(mc.screen==null)stack=mc.player.getMainHandItem();
        else return;
        track(stack);
    }
    static void track(ItemStack stack){
        String id=Guide.key(stack.getItem());
        if(!target.equals(id)){target=id;held=0;}
        if(!id.isEmpty() && ++held==10 && Guide.chapterOf(id)>=0)GuideScreen.open(id);
    }
}
