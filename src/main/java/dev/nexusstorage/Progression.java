package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

final class Progression {
    static void register(){
        var crystal=Nexus.BLOCKS.registerBlock("resonant_crystal",Block::new,BlockBehaviour.Properties.of().strength(3,8));
        var matrix=Nexus.BLOCKS.registerBlock("resonant_matrix",Matrix::new,BlockBehaviour.Properties.of().strength(-1,3600000).pushReaction(PushReaction.BLOCK).randomTicks());
        Nexus.ITEMS.registerSimpleBlockItem(crystal);Nexus.ITEMS.registerSimpleBlockItem(matrix);
        for(String id:new String[]{"resonant_shard","etched_board","resonant_chip"})
            Nexus.ITEMS_REF.put(id,Nexus.ITEMS.registerSimpleItem(id));
        Nexus.ITEMS_REF.put("matrix_extractor",Nexus.ITEMS.registerSimpleItem("matrix_extractor",new Item.Properties().durability(16)));
    }
    static final class Matrix extends Block{
        Matrix(Properties p){super(p);}
        @Override protected void randomTick(BlockState s,ServerLevel level,BlockPos pos,RandomSource rng){
            if(rng.nextInt(6)!=0)return;
            var target=pos.relative(Direction.getRandom(rng));
            if(level.hasChunkAt(target)&&level.isEmptyBlock(target))
                level.setBlockAndUpdate(target,Block.byItem(Guide.item("resonant_crystal")).defaultBlockState());
        }
        @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState s,Level l,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
            if(!held.is(Guide.item("matrix_extractor")))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if(l instanceof ServerLevel level && player instanceof ServerPlayer p && !p.isSpectator()&&p.mayBuild()&&level.mayInteract(p,pos)){
                var event=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(l,pos,s,p);
                if(!net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled() && l.getBlockState(pos)==s&&l.removeBlock(pos,false)){
                    p.getInventory().placeItemBackInInventory(asItem().getDefaultInstance());
                    held.hurtAndBreak(1,p,net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
                }
            }
            return ItemInteractionResult.SUCCESS;
        }
    }
    static boolean press(Device d,ServerPlayer p,ItemStack held){
        boolean rare=held.is(Guide.item("resonant_shard"));
        int cost=rare?16000:4000;
        if(!rare&&!held.is(Guide.item("logic")) ||d.power.getEnergyStored()<cost){
            Device.tell(p,"Use circuito lógico ou fragmento · "+cost+" FE");return false;
        }
        held.shrink(1);d.spend(cost);
        p.getInventory().placeItemBackInInventory(Guide.item(rare?"resonant_chip":"etched_board").getDefaultInstance());
        return true;
    }
}
