package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Fixed 3x2x2 mixer. All inventories live in the controller, never in a port. */
final class Pg25Mixer {
    static final String ID="pg25_mixer", CASING="pg25_casing";
    static final String WATER="pg25_water_port", CONCENTRATE="pg25_concentrate_port",
        OUTPUT="pg25_output_port", ENERGY="pg25_energy_port";
    static boolean part(String id){
        return id.equals(CASING)||id.equals(WATER)||id.equals(CONCENTRATE)||id.equals(OUTPUT)||id.equals(ENERGY);
    }
    static Direction front(Device d){return d.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);}
    // Coordinates relative to the upper front controller: left, back, down.
    static BlockPos at(Device d,int x,int z,int y){
        return d.getBlockPos().relative(front(d).getClockWise(),x).relative(front(d).getOpposite(),z).below(y);
    }
    static String expected(int x,int z,int y){
        if(z==0&&x==0&&y==0)return ID;
        if(z==1&&y==1)return x==1?WATER:x==-1?CONCENTRATE:OUTPUT;
        if(z==1&&y==0&&x==0)return ENERGY;
        return CASING;
    }
    static boolean formed(Device d){
        if(d.isRemoved()||!(d.getLevel() instanceof ServerLevel l))return false;
        for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
            var p=at(d,x,z,y);
            if(!l.hasChunkAt(p)||!(l.getBlockEntity(p) instanceof Device n)||n.isRemoved()
                ||!n.is(expected(x,z,y))||!n.owner.equals(d.owner)||front(n)!=front(d))return false;
        }
        return true;
    }
    static int section(int x,int z,int y){return 1+x+1+3*z+6*y;}
    static void setSection(Device casing,int role){
        var s=casing.getBlockState();
        if(s.getValue(Chassis.MixerCasing.SECTION)!=role)
            casing.server().setBlock(casing.getBlockPos(),s.setValue(Chassis.MixerCasing.SECTION,role),2);
    }
    static int casingSection(Device casing){
        var l=casing.server();
        for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
            if(!expected(x,z,y).equals(CASING))continue;
            var p=at(casing,-x,-z,-y);
            if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device d&&d.is(ID)
                &&d.owner.equals(casing.owner)&&front(d)==front(casing)&&formed(d))return section(x,z,y);
        }
        return 0;
    }
    static void visuals(Device d,boolean formed){
        var l=d.server();
        for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
            if(!expected(x,z,y).equals(CASING))continue;
            var p=at(d,x,z,y);
            if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device n&&n.is(CASING)
                &&n.owner.equals(d.owner)&&front(n)==front(d))setSection(n,formed?section(x,z,y):0);
        }
    }
    static Device controller(Device port){
        if(port.isRemoved()||!(port.getLevel() instanceof ServerLevel l))return null;
        int x=port.is(WATER)?1:port.is(CONCENTRATE)?-1:0;
        int y=port.is(ENERGY)?0:1;
        var p=at(port,-x,-1,-y);
        if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device d&&d.is(ID)&&d.owner.equals(port.owner)
            &&front(d)==front(port)&&formed(d))return d;
        return null;
    }
    static boolean rear(Device d,Direction side){return side==front(d).getOpposite();}
    // Capabilities can be cached by pipes. Resolve the controller on each operation,
    // including after dismantling/rebuilding or a chunk unloading.
    static IFluidHandler fluid(Device port,Direction side){
        if(!rear(port,side)||!(port.is(WATER)||port.is(CONCENTRATE)||port.is(OUTPUT)))return null;
        int index=port.is(WATER)?0:port.is(CONCENTRATE)?1:2;
        return new IFluidHandler(){
            private FluidTank tank(){
                var d=controller(port);
                return d==null?null:d.thermal.tanks[index];
            }
            public int getTanks(){return 1;}
            public FluidStack getFluidInTank(int i){var t=tank();return i==0&&t!=null?t.getFluid():FluidStack.EMPTY;}
            public int getTankCapacity(int i){var t=tank();return i==0&&t!=null?t.getCapacity():0;}
            public boolean isFluidValid(int i,FluidStack f){var t=tank();return i==0&&index!=2&&t!=null&&t.isFluidValid(f);}
            public int fill(FluidStack f,FluidAction a){var t=tank();return index!=2&&t!=null?t.fill(f,a):0;}
            public FluidStack drain(FluidStack f,FluidAction a){var t=tank();return index==2&&t!=null?t.drain(f,a):FluidStack.EMPTY;}
            public FluidStack drain(int n,FluidAction a){var t=tank();return index==2&&t!=null?t.drain(n,a):FluidStack.EMPTY;}
        };
    }
    static IEnergyStorage energy(Device port,Direction side){
        if(!port.is(ENERGY)||!rear(port,side))return null;
        return new IEnergyStorage(){
            public int receiveEnergy(int n,boolean sim){var d=controller(port);return d==null?0:d.power.receiveEnergy(n,sim);}
            public int getEnergyStored(){var d=controller(port);return d==null?0:d.power.getEnergyStored();}
            public int getMaxEnergyStored(){var d=controller(port);return d==null?0:d.power.getMaxEnergyStored();}
            public int extractEnergy(int n,boolean sim){return 0;}
            public boolean canExtract(){return false;}
            public boolean canReceive(){return controller(port)!=null;}
        };
    }
}
