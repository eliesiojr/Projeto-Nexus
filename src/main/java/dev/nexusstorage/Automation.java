package dev.nexusstorage;

import net.minecraft.core.Direction;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemHandlerHelper;

final class Automation {
    static boolean kind(String id){return switch(id){
        case "stock_interface","formation_plane","annihilation_plane","level_emitter"->true;
        default->false;
    };}
    static boolean device(Device d){return kind(d.kind);}
    static long count(Grid g,ItemStack item){
        if(item.isEmpty())return 0;
        long total=0;
        for(var disk:g.disks()){
            var e=disk.find(item);if(e!=null)total+=e.count;
        }
        return total;
    }
    // Opposite interfaces exchange a filtered resource without merging the two channel budgets.
    static boolean bridge(Grid source,Device sender,Device receiver){
        if(!receiver.is("stock_interface") || !sender.owner.equals(receiver.owner) ||
           !ItemStack.isSameItemSameComponents(sender.sample,receiver.sample) ||
           !receiver.getBlockPos().relative(receiver.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)).equals(sender.getBlockPos()))return false;
        var target=Grid.scan(receiver);
        if(!target.online(receiver)||target.controller==source.controller||target.nodes.contains(sender)
            || receiver.requireSignal&&!target.level.hasNeighborSignal(receiver.getBlockPos()))return false;
        long missing=sender.threshold-count(target,sender.sample);
        long available=count(source,sender.sample)-receiver.threshold;
        int max=(int)Math.min(64,Math.min(missing,available));
        if(max<=0)return false;
        for(var disk:source.disks()){
            var e=disk.find(sender.sample);if(e==null)continue;
            int n=target.deposit(e.sample.copyWithCount((int)Math.min(e.count,max)));
            if(n>0){disk.take(e,n);source.store.setDirty();return true;}
        }
        return false;
    }
    static void run(Grid g,Device d){
        if(!g.online(d)||d.sample.isEmpty())return;
        var state=d.getBlockState();
        Direction front=state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        var pos=d.getBlockPos().relative(front);
        if(!g.level.hasChunkAt(pos))return;
        if(d.is("level_emitter")){
            boolean on=count(g,d.sample)>=d.threshold;
            if(state.getValue(BlockStateProperties.POWERED)!=on)
                g.level.setBlockAndUpdate(d.getBlockPos(),state.setValue(BlockStateProperties.POWERED,on));
            return;
        }
        if(d.is("stock_interface")){
            if(g.level.getBlockEntity(pos) instanceof Device other){bridge(g,d,other);return;}
            d.face=front;
            var h=g.handler(d);if(h==null)return;
            int need=d.threshold;
            for(int k=0;k<h.getSlots()&&need>0;k++){
                var item=h.getStackInSlot(k);
                if(ItemStack.isSameItemSameComponents(item,d.sample))need-=item.getCount();
            }
            if(need<=0)return;
            for(var disk:g.disks()){
                var entry=disk.find(d.sample);
                if(entry==null)continue;
                int n=(int)Math.min(entry.count,Math.min(need,d.sample.getMaxStackSize()));
                int sent=n-ItemHandlerHelper.insertItemStacked(h,d.sample.copyWithCount(n),false).getCount();
                if(sent>0){disk.take(entry,sent);g.store.setDirty();}
                return;
            }
            if(!d.blocking||g.level.getGameTime()%20!=0)return;
            for(var worker:g.active)if(worker.compute()&&!worker.recipes.isEmpty())return;
            for(var provider:g.active)if(provider.is("provider"))for(String id:provider.recipes){
                var recipe=Manufacturing.recipe(g,id);
                if(recipe!=null&&ItemStack.isSameItemSameComponents(recipe.getResultItem(g.level.registryAccess()),d.sample)){
                    Manufacturing.order(g,id,1);return;
                }
            }
            return;
        }
        // World changes require an online owner, a simulated player and normal block events.
        var owner=g.level.getServer().getPlayerList().getPlayer(d.owner);
        if(owner==null||owner.isSpectator()||owner.level()!=g.level||!g.level.mayInteract(owner,pos)
                ||!g.level.getWorldBorder().isWithinBounds(pos))return;
        if(!(d.sample.getItem() instanceof BlockItem bi)||!d.sample.getComponentsPatch().isEmpty())return;
        var block=bi.getBlock();
        if(block instanceof EntityBlock||block instanceof FallingBlock||block.defaultBlockState().hasBlockEntity())return;
        var fp=net.neoforged.neoforge.common.util.FakePlayerFactory.get(g.level,
            new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(("nexus-"+d.owner).getBytes(java.nio.charset.StandardCharsets.UTF_8)),"[Nexus]"));
        fp.setPos(d.getBlockPos().getCenter());
        if(d.is("formation_plane")){
            if(!g.level.isEmptyBlock(pos)||!block.defaultBlockState().isCollisionShapeFullBlock(g.level,pos))return;
            for(var disk:g.disks()){
                var entry=disk.find(d.sample);if(entry==null)continue;
                fp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,d.sample.copyWithCount(1));
                try{
                    var hit=new net.minecraft.world.phys.BlockHitResult(d.getBlockPos().getCenter().relative(front,.5),front,d.getBlockPos(),false);
                    var context=new net.minecraft.world.item.context.UseOnContext(fp,net.minecraft.world.InteractionHand.MAIN_HAND,hit);
                    if(fp.getMainHandItem().useOn(context).consumesAction()&&g.level.getBlockState(pos).is(block)){
                        disk.take(entry,1);g.store.setDirty();
                    }
                }finally{fp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);}
                return;
            }
        }else{
            var target=g.level.getBlockState(pos);
            if(!target.is(block)||target.getDestroySpeed(g.level,pos)<0||target.requiresCorrectToolForDrops()||
                !target.getFluidState().isEmpty()||!g.level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS))return;
            var drops=Block.getDrops(target,g.level,pos,null,fp,ItemStack.EMPTY);
            if(drops.size()!=1||drops.getFirst().getCount()!=1||!ItemStack.isSameItemSameComponents(drops.getFirst(),d.sample))return;
            if(Grid.add(g.disks(),d.sample,g.level,true)!=1)return;
            var event=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(g.level,pos,target,fp);
            if(net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled() || g.level.getBlockState(pos)!=target)return;
            if(g.level.removeBlock(pos,false)&&g.deposit(d.sample)==0)Block.popResource(g.level,pos,d.sample.copy());
        }
    }
}
