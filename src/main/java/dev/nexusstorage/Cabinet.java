package dev.nexusstorage;

import java.util.List;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The upper-left head owns the cabinet. No block entity is merged or moved. */
final class Cabinet {
    private static boolean insert(Device d){return d.is("drive")||d.is("storage_shelf") || d.is("compute_shelf");}
    static final IntegerProperty NET_PORT=IntegerProperty.create("net_port",0,5);
    static final BooleanProperty PSU_INSTALLED=BooleanProperty.create("psu_installed");
    static final int DATA=1,LINK_DOWN=2,FE_DOWN=3,LINK_REAR=4,FE_REAR=5;
    static final BooleanProperty THERMAL_PORT=BooleanProperty.create("thermal_port");
    static final IntegerProperty FRAME=IntegerProperty.create("frame",0,15);
    static final IntegerProperty CORNER=IntegerProperty.create("frame",0,3);
    static boolean shelf(Device d){
        if(!d.is("drive"))return insert(d);
        Device h=head(d);return h!=null && h!=d || ServerRack.hardware(d)>0;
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
        if(h!=null||!part.is("drive")||ServerRack.hardware(part)>0)return h;
        return storageHead(part);
    }
    private static Device driveAt(Device d,Direction dir){
        Device n=ServerRack.neighbor(d,dir);
        return n!=null && n.is("drive") && ServerRack.hardware(n)==0 && aligned(n,d.getBlockState().getValue(HORIZONTAL_FACING)) && fixedHead(n)==null?n:null;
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
        Device row=d,side=ServerRack.neighbor(d,right);
        for(int y=0;y<3;y++){
            boolean a=row!=null&&head(row)==d,b=side!=null&&head(side)==d;
            if(!a||!b){
                // A lone lower-right panel cannot find its root through a missing left panel.
                return y==2&&!a&&!b&&!(aligned(side,d.getBlockState().getValue(HORIZONTAL_FACING))&&head(side)==null);
            }
            if(y<2){
                row=ServerRack.neighbor(row,Direction.DOWN);
                side=ServerRack.neighbor(side,Direction.DOWN);
            }
        }
        return true;
    }
    // Resolve from live members, never from synchronized render flags.
    static int netPort(Device part){
        if(!part.modularFront()||part.isRemoved()||!(part.getLevel() instanceof ServerLevel))return 0;
        var root=head(part);
        if(root==null||!root.is("server_rack")||!formed(root))return 0;
        int row=root.getBlockPos().getY()-part.getBlockPos().getY();
        if(row==0)return DATA;
        var bottom=bottom(root);
        if(part.getBlockPos().getY()!=bottom.getBlockPos().getY())return 0;
        return (row==1?LINK_DOWN:LINK_REAR)+(part==bottom?0:1);
    }
    static int psuSlot(int port){
        return switch(port){case LINK_DOWN,LINK_REAR->1;case FE_DOWN,FE_REAR->2;default->0;};
    }
    static boolean socket(int port,Direction front,Direction outward){
        return switch(port){
            case DATA->outward==Direction.UP||outward==front.getOpposite();
            case LINK_DOWN,FE_DOWN->outward==Direction.DOWN;
            case LINK_REAR,FE_REAR->outward==front.getOpposite();
            default->false;
        };
    }
    static int socket(Device part,Direction outward){
        int port=netPort(part);
        return port!=0&&socket(port,part.getBlockState().getValue(HORIZONTAL_FACING),outward)?port:0;
    }
    // The FE and LINK plugs sit side by side. They must not form a lateral bridge.
    static boolean separate(Device a,Device b){
        if(a.cable()==0||b.cable()==0||a.getBlockPos().getY()!=b.getBlockPos().getY())return false;
        for(var dir:Direction.values()){
            if(dir==Direction.DOWN)continue;
            var x=ServerRack.neighbor(a,dir);
            if(x==null||!x.modularShelf())continue;
            int left=psuSlot(socket(x,dir.getOpposite()));
            if(left==0)continue;
            var y=ServerRack.neighbor(b,dir);
            if(y!=null&&psuSlot(socket(y,dir.getOpposite()))==3-left&&head(x)==head(y))return true;
        }
        return false;
    }
    static Device networkHead(Device part,Direction outward){
        return switch(socket(part,outward)){case DATA,LINK_DOWN,LINK_REAR->head(part);default->null;};
    }
    static Device energyHead(Device part,Direction outward){
        return switch(socket(part,outward)){case FE_DOWN,FE_REAR->head(part);default->null;};
    }
    static IEnergyStorage energy(Device part,Direction side){
        var root=energyHead(part,side);
        if(root==null)return null;
        return new IEnergyStorage(){
            public boolean canReceive(){return !root.isRemoved()&&energyHead(part,side)==root;}
            public int receiveEnergy(int amount,boolean simulate){return canReceive()?root.power.receiveEnergy(amount,simulate):0;}
            public int getEnergyStored(){return canReceive()?root.power.getEnergyStored():0;}
            public int getMaxEnergyStored(){return canReceive()?root.power.getMaxEnergyStored():0;}
            public int extractEnergy(int amount,boolean simulate){return 0;}
            public boolean canExtract(){return false;}
        };
    }
    static Device linkNeighbor(Device root){
        if(!formed(root))return null;
        var tip=bottom(root);
        var outward=tip.getBlockPos().getY()==root.getBlockPos().getY()-1?Direction.DOWN:root.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
        return ServerRack.neighbor(tip,outward);
    }
    // Both physical PG25 sockets occupy the rear of row two in either cabinet size.
    static Device thermalHead(Device part){
        var h=head(part);
        return h!=null&&h.is("server_rack")&&formed(h)&&part.getBlockPos().getY()==h.getBlockPos().getY()-1?h:null;
    }
    static Device thermalHead(Device part,Direction outward){
        return part.getBlockState().hasProperty(HORIZONTAL_FACING)&&outward==part.getBlockState().getValue(HORIZONTAL_FACING).getOpposite()?thermalHead(part):null;
    }
    static List<Device> thermalPorts(Device root){
        if(!root.is("server_rack")||!formed(root))return List.of();
        var left=ServerRack.neighbor(root,Direction.DOWN);
        var right=ServerRack.neighbor(left,root.getBlockState().getValue(HORIZONTAL_FACING).getCounterClockWise());
        return List.of(left,right);
    }
    private static Device fixedHead(Device part){
        var facing=part.getBlockState().getValue(HORIZONTAL_FACING);
        Device match=null;
        for(int col=0;col<2;col++){
            var row=col==0?part:ServerRack.neighbor(part,facing.getClockWise());
            boolean compute=part.is("compute_shelf")||ServerRack.hardware(part)>0;
            for(int depth=0;depth<3 && aligned(row,facing);depth++){
                if(fixed(row)){
                    if(compute && row.is("storage_rack"))break;
                    if(match!=null)return null;
                    match=row;break;
                }
                compute|=row.is("compute_shelf")||ServerRack.hardware(row)>0;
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
            if(state.hasProperty(THERMAL_PORT))next=next.setValue(THERMAL_PORT,thermalHead(d)!=null);
            if(state.hasProperty(ServerRack.HARDWARE))next=next.setValue(ServerRack.HARDWARE,ServerRack.hardware(d));
            if(d.is("server_rack"))next=ServerRack.hardwareState(d,next);
            var root=head(d);
            if(state.hasProperty(NET_PORT)){
                int port=netPort(d),slot=psuSlot(port);
                next=next.setValue(NET_PORT,port);
                if(state.hasProperty(PSU_INSTALLED))next=next.setValue(PSU_INSTALLED,slot!=0&&!root.rear[slot].isEmpty());
                if(port!=state.getValue(NET_PORT))level.invalidateCapabilities(p);
            }
            if(insert(d)&&root!=d){
                var open=net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
                next=next.setValue(open,root!=null && root.getBlockState().getValue(open));
            }
            if(next!=state){level.setBlock(p,next,3);Grid.invalidate();}
        }
    }
}
