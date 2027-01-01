package dev.nexusstorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

record SavePattern(int menuId,ResourceLocation recipe) implements CustomPacketPayload {
    static final Type<SavePattern> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Nexus.ID,"save_pattern"));
    static final StreamCodec<RegistryFriendlyByteBuf,SavePattern> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,SavePattern::menuId,ResourceLocation.STREAM_CODEC,SavePattern::recipe,SavePattern::new);
    @Override public Type<SavePattern> type(){return TYPE;}
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToServer(TYPE,CODEC,(packet,context)->{
            if(context.player() instanceof ServerPlayer user && user.containerMenu instanceof ViewerMenu menu
                && menu.containerId==packet.menuId && menu.host!=null && menu.stillValid(user)){
                String result=menu.save(user,packet.recipe);
                Device.tell(user,result);
                if(result.startsWith("Gravado "))menu.host.openPatterns(user);
            }
        });
    }
}
