package dev.nexusstorage;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

class Chassis extends DeviceBlock {
    Chassis(String kind,Properties props){super(kind,props);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(HORIZONTAL_FACING);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        return defaultBlockState().setValue(HORIZONTAL_FACING,ctx.getHorizontalDirection().getOpposite());
    }
    static final class MixerCasing extends Chassis {
        static final net.minecraft.world.level.block.state.properties.IntegerProperty SECTION=
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("section",0,12);
        MixerCasing(String id,Properties props){super(id,props);registerDefaultState(defaultBlockState().setValue(SECTION,0));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(SECTION);}
        @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.util.RandomSource rng){
            if(level.getBlockEntity(pos) instanceof Device d)Pg25Mixer.setSection(d,Pg25Mixer.casingSection(d));
        }
    }
    static final class VTowerCasing extends Chassis {
        static final net.minecraft.world.level.block.state.properties.IntegerProperty SECTION=
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("section",0,Pg25Tower.SECTION_MAX);
        VTowerCasing(String id,Properties props){super(id,props);registerDefaultState(defaultBlockState().setValue(SECTION,0));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(SECTION);}
        @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.util.RandomSource rng){
            if(level.getBlockEntity(pos) instanceof Device d)Pg25Tower.checkSection(d);
        }
    }
    static final class TowerWall extends Chassis {
        static final net.minecraft.world.level.block.state.properties.IntegerProperty COURSE=net.minecraft.world.level.block.state.properties.IntegerProperty.create("course",0,3);
        TowerWall(String id,Properties props){super(id,props);registerDefaultState(defaultBlockState().setValue(COURSE,0));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(COURSE);}
        static Device controller(Device wall){
            var l=wall.server();var pos=wall.getBlockPos();
            for(var front:net.minecraft.core.Direction.Plane.HORIZONTAL){
                for(int y=0;y<6;y++)for(int offset=-1;offset<=1;offset++)for(int depth=0;depth<=2;depth++){
                    if(depth==1&&offset==0)continue;
                    var p=pos.below(y).relative(front,depth).relative(front.getClockWise(),offset);
                    if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device d&&d.is("mixing_tower")
                        &&d.owner.equals(wall.owner)&&d.getBlockState().getValue(HORIZONTAL_FACING)==front&&d.thermal.height()>y&&d.thermal.height()>=2)return d;
                }
            }
            return null;
        }
        @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.util.RandomSource rng){
            if(level.getBlockEntity(pos) instanceof Device d&&state.getValue(COURSE)!=0&&controller(d)==null)
                level.setBlock(pos,state.setValue(COURSE,0),2);
        }
    }
    static final class Signal extends Chassis {
        Signal(String id,Properties p){super(id,p);registerDefaultState(defaultBlockState().setValue(POWERED,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(POWERED);
        }
        @Override protected boolean isSignalSource(BlockState s){return true;}
        @Override protected int getSignal(BlockState s,net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos p,net.minecraft.core.Direction dir){return s.getValue(POWERED)?15:0;}
    }
    static final class Adaptive extends Chassis {
        static final net.minecraft.world.level.block.state.properties.BooleanProperty CAP=net.minecraft.world.level.block.state.properties.BooleanProperty.create("cap");
        Adaptive(String id,Properties props){super(id,props);registerDefaultState(defaultBlockState().setValue(CAP,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(CAP);
        }
        private boolean cap(BlockState above){
            return kind.equals("tower_casing")?!above.is(this):!above.isAir()&&above.getFluidState().isEmpty();
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
            return super.getStateForPlacement(ctx).setValue(CAP,cap(ctx.getLevel().getBlockState(ctx.getClickedPos().above())));
        }
        @Override protected BlockState updateShape(BlockState state,net.minecraft.core.Direction dir,BlockState adjacent,
            net.minecraft.world.level.LevelAccessor world,net.minecraft.core.BlockPos here,net.minecraft.core.BlockPos there){
            return dir==net.minecraft.core.Direction.UP?state.setValue(CAP,cap(adjacent)):state;
        }
    }
    static class CabinetPart extends Chassis {
        CabinetPart(String id,Properties props){
            super(id,props);
            registerDefaultState(defaultBlockState().setValue(OPEN,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);
            b.add(OPEN,this instanceof Shelf?Cabinet.FRAME:Cabinet.CORNER);
            if(this instanceof Shelf)b.add(Cabinet.THERMAL_PORT);
        }
        @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel level,
                                      net.minecraft.core.BlockPos pos,net.minecraft.util.RandomSource rng){
            Cabinet.refresh(level,pos);
        }
    }
    static final class Shelf extends CabinetPart {
        Shelf(String id,Properties props){
            super(id,props);
            registerDefaultState(defaultBlockState().setValue(Cabinet.THERMAL_PORT,false).setValue(ServerRack.HARDWARE,0).setValue(Cabinet.NET_PORT,0).setValue(Cabinet.PSU_INSTALLED,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(ServerRack.HARDWARE,Cabinet.NET_PORT,Cabinet.PSU_INSTALLED);
        }
    }
    static final class Rack extends Chassis {
        Rack(String kind,Properties props){
            super(kind,props);
            registerDefaultState(defaultBlockState().setValue(OPEN,false).setValue(POWERED,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);
            b.add(OPEN,POWERED);
        }
    }
}
