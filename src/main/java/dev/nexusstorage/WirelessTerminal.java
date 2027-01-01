package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

final class WirelessTerminal extends Item {
    WirelessTerminal(Properties p){super(p);}
    static boolean host(Device d){return d.is("terminal")||d.is("patterns");}
    static boolean attached(Device host,Device module){
        return host(host)&&(module.is("range_booster")||module.is("dimensional_relay"));
    }
    static void bind(ServerPlayer p,Device host,ItemStack held){
        if(!p.getUUID().equals(host.owner)||p.isSpectator()||!(host.is("terminal")||host.is("patterns")))return;
        CustomData.update(DataComponents.CUSTOM_DATA,held,t->{
            t.putUUID("terminal",host.identity);
            t.putLong("pos",host.getBlockPos().asLong());
            t.putString("world",host.server().dimension().location().toString());
        });
        Device.tell(p,"Vinculado · "+host.getBlockPos().toShortString());
    }
    static Device resolve(ServerPlayer player,ItemStack remote){
        if(player.isSpectator()||!(remote.getItem() instanceof WirelessTerminal))return null;
        var tag=remote.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        var id=ResourceLocation.tryParse(tag.getString("world"));
        if(id==null || !tag.hasUUID("terminal"))return null;
        var level=player.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
        var pos=BlockPos.of(tag.getLong("pos"));
        if(level==null||!level.hasChunkAt(pos)||!(level.getBlockEntity(pos) instanceof Device host)
            ||host.isRemoved()||!(host.is("terminal")||host.is("patterns"))
            ||!host.identity.equals(tag.getUUID("terminal"))||!host.owner.equals(player.getUUID()))return null;
        var grid=Grid.scan(host);
        if(!grid.online(host))return null;
        int range=32;
        for(var dir:Direction.values()){
            var d=ServerRack.neighbor(host,dir);
            if(d==null||!grid.active.contains(d))continue;
            if(d.is("dimensional_relay"))return host;
            if(d.is("range_booster"))range+=32;
        }
        return player.level()==level&&player.distanceToSqr(pos.getCenter())<=range*range?host:null;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player player,InteractionHand hand){
        var remote=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p){
            var host=resolve(p,remote);
            if(host==null)Device.tell(p,"Confira vínculo, alcance, energia e carregamento do terminal");
            else p.openMenu(new SimpleMenuProvider((i,inv,u)->{
                var menu=new TerminalMenu(i,inv,host,host.is("patterns"));menu.remoteHand=hand;return menu;
            },Component.literal("Nexus · Sem fio")));
        }
        return InteractionResultHolder.sidedSuccess(remote,l.isClientSide);
    }
}
