package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

final class Cable extends DeviceBlock {
    enum Mount implements StringRepresentable {
        FREE(null), FLOOR(Direction.DOWN), NORTH(Direction.NORTH), SOUTH(Direction.SOUTH),
        WEST(Direction.WEST), EAST(Direction.EAST), CEILING(Direction.UP);
        final Direction side;
        Mount(Direction dir){side=dir;}
        public String getSerializedName(){return name().toLowerCase(Locale.ROOT);}
        static Mount of(Direction d){for(var m:values())if(m.side==d)return m;return FREE;}
    }
    static final EnumProperty<Mount> MOUNT=EnumProperty.create("mount",Mount.class);
    static final Map<Direction,BooleanProperty> ENDS=PipeBlock.PROPERTY_BY_DIRECTION;
    Cable(String kind,Properties properties){
        super(kind,properties.dynamicShape());
        var s=defaultBlockState().setValue(MOUNT,Mount.FREE);
        for(var key:ENDS.values())s=s.setValue(key,false);
        registerDefaultState(s);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(MOUNT);
        ENDS.values().forEach(b::add);
    }
    static boolean supported(BlockGetter world,BlockPos p,Direction d){
        if(d==null)return false;
        var n=p.relative(d);
        var state=world.getBlockState(n);
        return !(state.getBlock() instanceof DeviceBlock) && state.isFaceSturdy(world,n,d.getOpposite());
    }
    static Mount choose(BlockGetter world,BlockPos p,Direction preferred){
        if(supported(world,p,preferred))return Mount.of(preferred);
        if(preferred!=null){
            var neighbor=world.getBlockState(p.relative(preferred));
            if(neighbor.hasProperty(MOUNT) && supported(world,p,neighbor.getValue(MOUNT).side))return neighbor.getValue(MOUNT);
        }
        for(var m:Mount.values())if(supported(world,p,m.side))return m;
        return Mount.FREE;
    }
    static boolean accepts(BlockState target,Direction direction){
        if(!(target.getBlock() instanceof DeviceBlock block))return false;
        if(target.hasProperty(Cabinet.NET_PORT)){
            int port=target.getValue(Cabinet.NET_PORT);
            if(port!=0||block instanceof ServerRack||target.getValue(Cabinet.THERMAL_PORT)||!block.kind.equals("drive")||target.getValue(ServerRack.HARDWARE)>0)
                return Cabinet.socket(port,target.getValue(BlockStateProperties.HORIZONTAL_FACING),direction.getOpposite());
        }
        return !(block instanceof ScreenPlate && block.kind.equals("provider")) ||
            target.getValue(BlockStateProperties.FACING)==direction.getOpposite();
    }
    private static boolean separate(BlockGetter world,BlockPos p,Direction side){
        if(side.getAxis().isVertical())return false;
        for(var dir:Direction.values()){
            if(dir==Direction.DOWN)continue;
            var a=world.getBlockState(p.relative(dir));
            if(!a.hasProperty(Cabinet.NET_PORT))continue;
            int port=a.getValue(Cabinet.NET_PORT);
            if(Cabinet.psuSlot(port)==0||!Cabinet.socket(port,a.getValue(BlockStateProperties.HORIZONTAL_FACING),dir.getOpposite()))continue;
            var right=a.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
            if(side!=(Cabinet.psuSlot(port)==1?right:right.getOpposite()))continue;
            var b=world.getBlockState(p.relative(dir).relative(side));
            if(b.hasProperty(Cabinet.NET_PORT)&&b.getValue(Cabinet.NET_PORT)==(port^1)
                &&a.getValue(BlockStateProperties.HORIZONTAL_FACING)==b.getValue(BlockStateProperties.HORIZONTAL_FACING))return true;
        }
        return false;
    }
    private static BlockState connections(BlockState state,BlockGetter world,BlockPos p){
        for(var d:Direction.values()){
            var n=world.getBlockState(p.relative(d));
            state=state.setValue(ENDS.get(d),accepts(n,d)&&(!(n.getBlock() instanceof Cable)||!separate(world,p,d)));
        }
        return state;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        BlockPos p=ctx.getClickedPos();
        var world=ctx.getLevel();
        var s=defaultBlockState().setValue(MOUNT,choose(world,p,ctx.getClickedFace().getOpposite()));
        return connections(s,world,p);
    }
    @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState adjacent,
            LevelAccessor world,BlockPos here,BlockPos there){
        var side=state.getValue(MOUNT).side;
        var s=connections(state,world,here);
        return side==dir || side==null?s.setValue(MOUNT,choose(world,here,side)):s;
    }

    // Both ends of a change of plane meet at the middle of the shared face.
    record Layout(Mount mount,int lines,int sockets,int centered){
        boolean has(int mask,Direction d){return (mask & (1<<d.ordinal()))!=0;}
        int coord(int axis){return mount.side==null?8:8+5*step(mount.side,axis);}
    }
    static Layout layout(BlockGetter level,BlockPos p,BlockState state){
        Mount mount=state.getValue(MOUNT);
        int lines=0,sockets=0,centered=0;
        for(var d:Direction.values()){
            if(!state.getValue(ENDS.get(d)))continue;
            var next=level.getBlockState(p.relative(d));
            int bit=1<<d.ordinal();
            lines|=bit;
            if(!next.is(state.getBlock()))sockets|=bit;
            if(next.hasProperty(Cabinet.NET_PORT) || (next.hasProperty(MOUNT) && next.getValue(MOUNT)!=mount) || next.getBlock() instanceof ScreenPlate || next.getBlock() instanceof DeviceBlock device && (device.kind.equals("link_hub")||device.kind.equals("controller")||device.kind.equals("data_switch")))centered|=bit;
        }
        return new Layout(mount,lines,sockets,centered);
    }
    double radius(){
        return switch(kind){
            case "cable_copper"->1;case "cable_cat5"->1.125;case "cable_cat6"->1.25;
            case "cable_cat7"->1.375;case "cable_cat8"->1.5;case "cable_fiber"->1.625;
            case "cable_advanced"->1.8125;default->2;
        };
    }
    static int step(Direction dir,int ax){
        return ax==0?dir.getStepX():ax==1?dir.getStepY():dir.getStepZ();
    }
    record Part(String model,int x,int y,int z) {}
    static List<Part> parts(Layout l){
        var out=new ArrayList<Part>();
        int x=l.coord(0)-8,y=l.coord(1)-8,z=l.coord(2)-8;
        var side=l.mount.side;
        boolean bridge=side!=null && l.centered!=0;
        String node="hub";
        if(!bridge && Integer.bitCount(l.lines)==2)
            for(var d:Direction.values())if(l.has(l.lines,d) && l.has(l.lines,d.getOpposite()))
                node=d.getAxis().getName();
        out.add(new Part(node,x,y,z));
        if(side!=null)out.add(new Part("foot_"+side.getName(),x,y,z));
        if(bridge){
            out.add(new Part("link_"+side.getOpposite().getName(),x,y,z));
            out.add(new Part("hub",0,0,0));
        }
        for(var d:Direction.values())if(l.has(l.lines,d)){
            boolean axial=side!=null && side.getAxis()==d.getAxis();
            boolean middle=bridge && (axial || l.has(l.centered,d));
            String name=d.getName()+(axial && !middle?"_long":"")+(l.has(l.sockets,d)?"_plug":"");
            out.add(new Part(name,middle?0:x,middle?0:y,middle?0:z));
        }
        return out;
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos pos,CollisionContext ctx){
        Layout l=layout(world,pos,s);
        double r=radius();
        VoxelShape shape=Shapes.empty();
        for(var part:parts(l)){
            String name=part.model;
            double w=r+(name.endsWith("_plug")?.55:.32);
            double[] a={8+part.x,8+part.y,8+part.z}, b=a.clone();
            for(var d:Direction.values())if(name.startsWith(d.getName()) || name.equals("foot_"+d.getName())){
                int ax=d.getAxis().ordinal();
                if(step(d,ax)<0)a[ax]=0;else b[ax]=16;
            }
            if(name.startsWith("link_"))for(int i=0;i<3;i++){a[i]=Math.min(a[i],8);b[i]=Math.max(b[i],8);}
            shape=Shapes.or(shape,box(Math.max(0,a[0]-w),Math.max(0,a[1]-w),Math.max(0,a[2]-w),
                Math.min(16,b[0]+w),Math.min(16,b[1]+w),Math.min(16,b[2]+w)));
        }
        return shape;
    }
}
