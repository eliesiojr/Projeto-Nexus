package dev.nexusstorage;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The upper-left head is the only network port. No block entity is merged or moved. */
final class Cabinet {
    private static boolean insert(Device d){return d.is("drive")||d.is("storage_shelf") || d.is("compute_shelf");}
    static final IntegerProperty FRAME=IntegerProperty.create("frame",0,15);
    static final IntegerProperty CORNER=IntegerProperty.create("frame",0,3);
    static boolean shelf(Device d){
        if(!d.is("drive"))return insert(d);
        Device h=head(d);return h!=null && h!=d;
    }
    static boolean root(Device d){return d.is("drive")?head(d)==d:fixed(d);}
    private static boolean fixed(Device d){return d.is("server_rack") || d.is("storage_rack");}
    private static boolean aligned(Device d,Direction face){
        return d!=null && (fixed(d)||insert(d)) && d.getBlockState().getValue(HORIZONTAL_FACING)==face;
    }
    static Device head(Device part){
        if(fixed(part))return part;
        if(!insert(part))return null;
        Device h=fixedHead(part);
        if(h!=null||!part.is("drive"))return h;
        return storageHead(part);
    }
    private static Device driveAt(Device d,Direction dir){
        Device n=ServerRack.neighbor(d,dir);
        return n!=null && n.is("drive") && aligned(n,d.getBlockState().getValue(HORIZONTAL_FACING)) && fixedHead(n)==null?n:null;
    }
    // Pair complete columns from the left. Never cross ownership, facing or unloaded chunks.
    private static Device storageHead(Device d){
        Direction right=d.getBlockState().getValue(HORIZONTAL_FACING).getCounterClockWise();
        Device top=d;
        for(int y=0;y<3;y++){
            Device up=driveAt(top,Direction.UP);
            if(up==null)break;
            if(y==2)return null;
            top=up;
        }
        Device left=top;
        int offset=0;
        while(offset<64){
            Device prev=driveAt(left,right.getOpposite());
            if(prev==null||driveAt(prev,Direction.UP)!=null||driveAt(prev,Direction.DOWN)==null)break;
            left=prev;offset++;
        }
        if(offset==64)return null;
        Device a=offset%2==0?top:driveAt(top,right.getOpposite());
        Device b=driveAt(a,right);
        if(b==null||driveAt(b,Direction.UP)!=null)return null;
        Device lowA=driveAt(a,Direction.DOWN), lowB=driveAt(b,Direction.DOWN);
        if(lowA==null||lowB==null)return null;
        if(d.getBlockPos().getY()==a.getBlockPos().getY()-2 &&
           (driveAt(lowA,Direction.DOWN)==null||driveAt(lowB,Direction.DOWN)==null))return null;
        return a;
    }
    static boolean formed(Device d){
        if(!fixed(d))return false;
        var right=d.getBlockState().getValue(HORIZONTAL_FACING).getCounterClockWise();
        Device row=d;
        for(int y=0;y<3;y++){
            if(y>0)row=ServerRack.neighbor(row,Direction.DOWN);
            Device side=row==null?null:ServerRack.neighbor(row,right);
            boolean a=row!=null&&head(row)==d,b=side!=null&&head(side)==d;
            if(!a||!b)return y==2&&!a&&!b;
        }
        return true;
    }
    private static Device fixedHead(Device part){
        var facing=part.getBlockState().getValue(HORIZONTAL_FACING);
        Device match=null;
        for(int col=0;col<2;col++){
            var row=col==0?part:ServerRack.neighbor(part,facing.getClockWise());
            boolean compute=part.is("compute_shelf");
            for(int depth=0;depth<3 && aligned(row,facing);depth++){
                if(fixed(row)){
                    if(compute && row.is("storage_rack"))break;
                    if(match!=null)return null;
                    match=row;break;
                }
                compute|=row.is("compute_shelf");
                row=ServerRack.neighbor(row,Direction.UP);
            }
        }
        return match;
    }
    static Device bottom(Device root){
        var row=root;
        for(int i=0;i<2;i++){
            var next=ServerRack.neighbor(row,Direction.DOWN);
            if(next==null || !shelf(next) || head(next)!=root)break;
            row=next;
        }
        return row;
    }
    static void attach(Device root,List<Device> links){
        if(!root(root))return;
        var facing=root.getBlockState().getValue(HORIZONTAL_FACING);
        Device row=root;
        for(int i=0;i<3;i++){
            if(i>0){
                row=ServerRack.neighbor(row,Direction.DOWN);
                if(row==null || !shelf(row) || head(row)!=root)break;
                links.add(row);
            }
            var side=ServerRack.neighbor(row,facing.getCounterClockWise());
            if(side!=null && shelf(side) && head(side)==root)links.add(side);
        }
    }
    static int mask(Device d){
        var controller=head(d);
        if(controller==null)return 0;
        var right=d.getBlockState().getValue(HORIZONTAL_FACING).getCounterClockWise();
        int bit=1,result=0;
        for(Direction dir:new Direction[]{right,Direction.DOWN,right.getOpposite(),Direction.UP}){
            var near=ServerRack.neighbor(d,dir);
            if(near!=null && head(near)==controller)result|=bit;
            bit<<=1;
        }
        return result;
    }
    // Open glass occupies a narrow strip of the air cell in front of its hinge.
    static BlockPos aimedDoor(net.minecraft.world.entity.player.Player player){
        var level=player.level();
        var start=player.getEyePosition();
        double reach=player.blockInteractionRange();
        var stop=player.pick(reach,1,false).getLocation();
        double distance=start.distanceTo(stop);
        var ray=player.getViewVector(1);
        BlockPos last=null,hit=null;double best=distance+.001;
        for(double t=0;t<=distance+.12;t+=.125){
            var cell=BlockPos.containing(start.add(ray.scale(Math.min(t,distance))));
            if(cell.equals(last))continue;
            last=cell;
            for(var front:Direction.Plane.HORIZONTAL){
                var p=cell.relative(front.getOpposite());
                if(!level.hasChunkAt(p))continue;
                var state=level.getBlockState(p);
                if(!(state.getBlock() instanceof Chassis.CabinetPart)||state.getValue(HORIZONTAL_FACING)!=front||
                   !state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN))continue;
                int bits=state.getValue(state.hasProperty(FRAME)?FRAME:CORNER);
                if(bits==0)continue;
                var edge=(bits&1)!=0?front.getClockWise():front.getCounterClockWise();
                var c=cell.getCenter().relative(edge,.455);
                double x=edge.getAxis()==Direction.Axis.X?.045:.5;
                double z=edge.getAxis()==Direction.Axis.Z?.045:.5;
                var cross=new net.minecraft.world.phys.AABB(c.x-x,c.y-.5,c.z-z,c.x+x,c.y+.5,c.z+z).clip(start,stop);
                if(cross.isPresent()&&start.distanceTo(cross.get())<best){
                    hit=p;best=start.distanceTo(cross.get());
                }
            }
        }
        return hit;
    }
    static boolean hinge(Device d,Direction front,double u){
        double left=front==Direction.NORTH || front==Direction.EAST?1-u:u;
        int mask=mask(d);
        return (mask&1)!=0?left<.10:left>.90;
    }
    static boolean accessible(Device d){
        return !(root(d)||shelf(d)) || d.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }
    static void toggle(Device part){
        var root=head(part);
        if(root==null)root=part;
        var members=new java.util.ArrayList<Device>(6);
        members.add(root);
        attach(root,members);
        boolean opening=!root.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
        for(var member:members){
            var next=member.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN,opening);
            member.server().setBlock(member.getBlockPos(),next,2);
        }
        root.server().playSound(null,root.getBlockPos(),opening?net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.35f,1.2f);
    }
    // Only schedule after topology changes. A seam never connects unrelated cabinets.
    static void refresh(ServerLevel level,BlockPos origin){
        for(var p:BlockPos.betweenClosed(origin.offset(-1,-2,-1),origin.offset(1,2,1))){
            if(!level.hasChunkAt(p) || !(level.getBlockEntity(p) instanceof Device d) || (!fixed(d)&&!insert(d)))continue;
            var prop=fixed(d)?CORNER:FRAME;
            var state=d.getBlockState();int m=mask(d);
            var next=state.setValue(prop,m);
            var root=head(d);
            if(insert(d)&&root!=d){
                var open=net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
                next=next.setValue(open,root!=null && root.getBlockState().getValue(open));
            }
            if(next!=state){level.setBlock(p,next,2);Grid.invalidate();}
        }
    }
}
