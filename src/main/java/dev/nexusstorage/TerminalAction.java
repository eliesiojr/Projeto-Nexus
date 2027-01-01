package dev.nexusstorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

record TerminalAction(int menu,int revision,String op,int index,String value) implements CustomPacketPayload {
    static final Type<TerminalAction> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Nexus.ID,"terminal_action"));
    static final StreamCodec<RegistryFriendlyByteBuf,TerminalAction> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,TerminalAction::menu,ByteBufCodecs.VAR_INT,TerminalAction::revision,
        ByteBufCodecs.stringUtf8(16),TerminalAction::op,ByteBufCodecs.VAR_INT,TerminalAction::index,
        ByteBufCodecs.stringUtf8(320),TerminalAction::value,TerminalAction::new);
    public Type<TerminalAction> type(){return TYPE;}
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToServer(TYPE,CODEC,(p,ctx)->{
            if(p.op.equals("close_glass") && ctx.player() instanceof ServerPlayer player){
                if(player.isSpectator() || !player.getMainHandItem().isEmpty() || player.containerMenu!=player.inventoryMenu)return;
                var at=Cabinet.aimedDoor(player);
                if(at!=null && player.serverLevel().getBlockEntity(at) instanceof Device d
                    && player.getUUID().equals(d.owner)&&Cabinet.head(d)!=null)Cabinet.toggle(d);
                return;
            }
            if(ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof TerminalMenu t
                && t.containerId==p.menu && t.stillValid(sp))t.act(p);
        });
    }
}
