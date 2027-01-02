package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

class DeviceBlock extends Block implements EntityBlock {
    final String kind;
    DeviceBlock(String kind,Properties props){super(props);this.kind=kind;}
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state){return new Device(pos,state);}
    @Override public void setPlacedBy(Level l,BlockPos pos,BlockState s,LivingEntity who,ItemStack stack){
        if(l.getBlockEntity(pos) instanceof Device d && who!=null){
            d.owner=who.getUUID();
            d.face=this instanceof ScreenPlate?s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING).getOpposite():who.getDirection();
            d.setChanged();Grid.invalidate();
            if(this instanceof Chassis.CabinetPart && l instanceof ServerLevel level)Cabinet.refresh(level,pos);
        }
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState state,BlockEntityType<T> type){
        if(l.isClientSide || (!kind.equals("controller") && !kind.equals("server_rack") && !ThermalProcess.processor(kind) && !kind.equals("generator") && !kind.equals("level_emitter"))) return null;
        return (world,pos,s,be)->{ if(be instanceof Device d) d.tick(); };
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack item,BlockState s,Level l,BlockPos p,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(item.isEmpty() || hand!=InteractionHand.MAIN_HAND || item.getItem() instanceof BlockItem && (!Automation.kind(kind)||player.isShiftKeyDown()) && (!kind.equals("importer") && !kind.equals("exporter") || player.isShiftKeyDown()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(!l.isClientSide && l.getBlockEntity(p) instanceof Device device && player instanceof ServerPlayer server)
            device.use(server,item,hit.getDirection(),hit.getLocation().y-p.getY());
        return ItemInteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){
        if(!player.getMainHandItem().isEmpty())return InteractionResult.PASS;
        if(l.getBlockEntity(p) instanceof Device d && player instanceof ServerPlayer server){
            if(this instanceof Chassis.CabinetPart && Cabinet.head(d)!=null && s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) && !player.isSpectator()
                && d.owner.equals(server.getUUID()) && hit.getDirection()==s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)){
                double u=hit.getDirection().getAxis()==Direction.Axis.Z?hit.getLocation().x-p.getX():hit.getLocation().z-p.getZ();
                if(Cabinet.hinge(d,hit.getDirection(),u)){Cabinet.toggle(d);return InteractionResult.SUCCESS;}
            }
            d.use(server,ItemStack.EMPTY,hit.getDirection(),hit.getLocation().y-p.getY());
        }
        return InteractionResult.SUCCESS;
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!s.is(next.getBlock()) && l instanceof ServerLevel level && l.getBlockEntity(p) instanceof Device d){
            if(d.is("mixing_tower"))d.thermal.join(0);
            if(d.is(Pg25Mixer.ID))Pg25Mixer.visuals(d,false);
            if(Pg25Tower.isTower(d.kind))Pg25Tower.visuals(d,false);
            for(int i=0;i<d.bays.length;i++)if(!d.bays[i].isEmpty())
                popResource(l,p,Storage.get(level).eject(d,i));
            for(var part:d.rear)popResource(l,p,part);
            for(var part:d.recovery)popResource(l,p,part);
            if(!d.is("importer") || !Storage.get(level).hold(d.owner,d.module,level))
                popResource(l,p,d.module);
            if(d.thermal!=null && d.thermal.items!=null)for(int slot=0;slot<3;slot++)
                popResource(l,p,d.thermal.items.getStackInSlot(slot));
            if(d.smart)popResource(l,p,Guide.item("smart_module").getDefaultInstance());
            for(var card:d.upgrades)if(!card.isEmpty())popResource(l,p,card);
            if(d.is("provider") && !d.recipes.isEmpty())
                popResource(l,p,new ItemStack(Nexus.ITEMS_REF.get("blank_pattern").get(),d.recipes.size()));
        }
        super.onRemove(s,l,p,next,moving);
        if(this instanceof Chassis.CabinetPart && !s.is(next.getBlock()) && l instanceof ServerLevel level)
            Cabinet.refresh(level,p);
    }
}
