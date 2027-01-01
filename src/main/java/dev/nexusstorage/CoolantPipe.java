package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.shapes.*;

final class CoolantPipe extends DeviceBlock {
    CoolantPipe(String id,Properties properties){
        super(id,properties);
        var s=defaultBlockState();
        for(var prop:Cable.ENDS.values())s=s.setValue(prop,false);
        registerDefaultState(s);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        Cable.ENDS.values().forEach(builder::add);
    }
    private boolean connects(BlockState other,Direction side){
        if(other.getBlock() instanceof ServerRack)return side.getAxis().isVertical()
            ||side==other.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        if(other.getBlock() instanceof Chassis.Shelf)return side==Direction.UP;
        if(kind.equals(Pg25Tower.PIPE))return other.getBlock() instanceof DeviceBlock b&&
            (b.kind.equals(Pg25Tower.PIPE)||b.kind.equals(Pg25Tower.DUAL)&&side==other.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
        return other.getBlock() instanceof DeviceBlock b && switch(b.kind){
            case "cooling_plant","coolant_pipe","chiller","pump","radiator"->true;
            default->false;
        };
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        var state=defaultBlockState();
        for(var side:Direction.values())state=state.setValue(Cable.ENDS.get(side),
            connects(ctx.getLevel().getBlockState(ctx.getClickedPos().relative(side)),side));
        return state;
    }
    @Override protected BlockState updateShape(BlockState s,Direction side,BlockState other,LevelAccessor world,BlockPos p,BlockPos q){
        return s.setValue(Cable.ENDS.get(side),connects(other,side));
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext ctx){
        var shape=box(6.5,6.5,6.5,9.5,9.5,9.5);
        for(var d:Direction.values())if(s.getValue(Cable.ENDS.get(d)))
            shape=Shapes.or(shape,box(d==Direction.WEST?0:6.15,d==Direction.DOWN?0:6.15,d==Direction.NORTH?0:6.15,
                d==Direction.EAST?16:9.85,d==Direction.UP?16:9.85,d==Direction.SOUTH?16:9.85));
        return shape;
    }
}