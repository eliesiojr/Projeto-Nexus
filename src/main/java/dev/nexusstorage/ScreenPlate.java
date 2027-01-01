package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.*;

final class ScreenPlate extends DeviceBlock {
    ScreenPlate(String kind,Properties properties){
        super(kind,properties);
        var s=defaultBlockState();
        for(var end:Cable.ENDS.values())s=s.setValue(end,false);
        registerDefaultState(s);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(BlockStateProperties.FACING);
        Cable.ENDS.values().forEach(b::add);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        var s=defaultBlockState().setValue(BlockStateProperties.FACING,ctx.getClickedFace());
        for(var dir:Direction.values())s=connect(s,dir,ctx.getLevel().getBlockState(ctx.getClickedPos().relative(dir)));
        return s;
    }
    private BlockState connect(BlockState s,Direction dir,BlockState neighbor){
        return s.setValue(Cable.ENDS.get(dir),neighbor.getBlock() instanceof Cable && (!kind.equals("provider")||dir==s.getValue(BlockStateProperties.FACING)));
    }
    @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState adjacent,
            net.minecraft.world.level.LevelAccessor world,BlockPos here,BlockPos there){
        return connect(state,dir,adjacent);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos pos,CollisionContext ctx){
        double t=switch(kind){case "importer"->6.1;case "exporter"->8.5;case "external"->6;case "provider"->4;default->3;};
        int a=t>4?3:1,b=16-a;
        var front=s.getValue(BlockStateProperties.FACING);
        var shape=switch(front){
            case NORTH -> box(a,a,16-t,b,b,16);
            case SOUTH -> box(a,a,0,b,b,t);
            case EAST -> box(0,a,a,t,b,b);
            case WEST -> box(16-t,a,a,16,b,b);
            case UP -> box(a,0,a,b,t,b);
            case DOWN -> box(a,16-t,a,b,16,b);
        };
        for(var dir:Direction.values())if(s.getValue(Cable.ENDS.get(dir))){
            shape=Shapes.or(shape,arm(dir),arm(front.getOpposite()));
        }
        return shape;
    }
    private static VoxelShape arm(Direction d){
        return box(d==Direction.WEST?0:6.75,d==Direction.DOWN?0:6.75,d==Direction.NORTH?0:6.75,
              d==Direction.EAST?16:9.25,d==Direction.UP?16:9.25,d==Direction.SOUTH?16:9.25);
    }
}
