package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

final class DataSwitch extends Chassis {
    DataSwitch(String id,Properties props) {
        super(id,props);
        registerDefaultState(defaultBlockState().setValue(UP,false).setValue(DOWN,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(UP,DOWN);
    }
    private static boolean extendsTo(BlockState state, Direction side) {
        if (!(state.getBlock() instanceof DeviceBlock b)) return false;
        if(state.hasProperty(Cabinet.NET_PORT)&&(state.getValue(Cabinet.NET_PORT)!=0||b instanceof ServerRack||state.getValue(Cabinet.THERMAL_PORT)))
            return state.getValue(Cabinet.NET_PORT)==Cabinet.DATA&&side==Direction.DOWN;
        return switch(b.kind) {
            case "pg_mixer","tower_casing","mixing_tower","cooling_plant","demineralizer","link_hub","coolant_pipe","pump","heat_sink","radiator","chiller" -> false;
            default -> true;
        };
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        var p=ctx.getClickedPos();
        return super.getStateForPlacement(ctx)
            .setValue(UP,extendsTo(ctx.getLevel().getBlockState(p.above()),Direction.UP))
            .setValue(DOWN,extendsTo(ctx.getLevel().getBlockState(p.below()),Direction.DOWN));
    }
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor world,BlockPos p,BlockPos q) {
        if (!d.getAxis().isVertical()) return s;
        return s.setValue(d==Direction.UP?UP:DOWN,extendsTo(other,d));
    }
    private static final VoxelShape BODY=box(0,4.64,0,16,11.36,16);
    private static final VoxelShape[] SHAPES=new VoxelShape[4];
    static {
        for(int i=0;i<4;i++)
            SHAPES[i]=Shapes.or(BODY,box(5.34,(i&1)!=0?0:3.61,5.34,10.66,(i&2)!=0?16:12.39,10.66));
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext ctx) {
        return SHAPES[(s.getValue(DOWN)?1:0)|(s.getValue(UP)?2:0)];
    }
}
