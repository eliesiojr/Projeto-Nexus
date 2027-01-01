package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import static dev.nexusstorage.Pg25Mixer.front;
import static dev.nexusstorage.Pg25Mixer.rear;

/** Three fixed hollow V towers. All persistent balances belong to the controller. */
final class Pg25Tower {
    static final String SMALL="pg25_tower_small", MEDIUM="pg25_tower_medium", LARGE="pg25_tower_large",
        CASING="pg25_tower_casing", MAKEUP="pg25_tower_makeup", ENERGY="pg25_tower_energy",
        DUAL="pg25_tower_dual", PIPE="pg25_dual_pipe";
    static final int SECTION_MAX=452;
    record Layout(String id,int w,int depth,int h,int rate,int offset){
        int mid(){return (w-1)/2;}
        int tank(){return Math.max(16000,rate*3);}
        // 30 seconds of nominal steady-state radiator (60%) + compressor (100%).
        int energy(){return rate*48;}
        int section(int x,int z,int y){return 1+offset+x+w*(z+depth*y);}
        String expected(int x,int z,int y){
            if(y==0){
                if(z==depth-1){
                    if(x==0)return MAKEUP;
                    if(x==mid())return DUAL;
                    if(x==w-1)return ENERGY;
                }
                return x==0||x==w-1||x==mid()||z==0||z==depth-1||z%3==0?CASING:null;
            }
            if(y==1&&z==0&&x==mid())return id;
            int inset=h==2?0:(w-2)*(h-1-y)/(2*(h-2));
            if(x<inset||x>=w-inset)return null;
            return x==inset||x==w-1-inset||z==0||z==depth-1||y==h-1?CASING:null;
        }
    }
    static final Layout[] LAYOUTS={
        new Layout(SMALL,3,2,2,2500,0),
        new Layout(MEDIUM,4,5,4,7500,12),
        new Layout(LARGE,5,9,8,17500,92)
    };
    static Layout layout(String id){for(var s:LAYOUTS)if(s.id.equals(id))return s;return null;}
    static boolean isTower(String id){return layout(id)!=null;}
    static boolean part(String id){return id.equals(CASING)||id.equals(MAKEUP)||id.equals(ENERGY)||id.equals(DUAL);}
    static int energyCapacity(String id){var s=layout(id);return s==null?3276800:s.energy();}
    static BlockPos at(Device d,Layout s,int x,int z,int y){
        return d.getBlockPos().relative(front(d).getClockWise(),x-s.mid()).relative(front(d).getOpposite(),z).above(y-1);
    }
    static BlockPos origin(Device part,Layout s,int x,int z,int y){
        return part.getBlockPos().relative(front(part).getClockWise(),s.mid()-x).relative(front(part),z).above(1-y);
    }
    static boolean formed(Device d){
        var s=layout(d.kind);
        if(s==null||d.isRemoved()||!(d.getLevel() instanceof ServerLevel l))return false;
        for(int y=0;y<s.h;y++)for(int z=0;z<s.depth;z++)for(int x=0;x<s.w;x++){
            var p=at(d,s,x,z,y);var expected=s.expected(x,z,y);
            if(!l.hasChunkAt(p))return false;
            if(expected==null){if(!l.isEmptyBlock(p))return false;continue;}
            if(!(l.getBlockEntity(p) instanceof Device n)||n.isRemoved()||!n.is(expected)
                ||!n.owner.equals(d.owner)||front(n)!=front(d))return false;
            if(n.is(CASING)){
                int role=n.getBlockState().getValue(Chassis.VTowerCasing.SECTION);
                if(role!=0&&role!=s.section(x,z,y))return false;
            }
        }
        return true;
    }
    static Device controller(Device port){
        if(port.isRemoved()||!(port.getLevel() instanceof ServerLevel l))return null;
        Device result=null;
        for(var s:LAYOUTS){
            int x=port.is(MAKEUP)?0:port.is(ENERGY)?s.w-1:port.is(DUAL)?s.mid():-1;
            if(x<0)continue;
            var p=origin(port,s,x,s.depth-1,0);
            if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device d&&d.is(s.id)&&d.owner.equals(port.owner)&&front(d)==front(port)&&formed(d)){
                if(result!=null)return null;
                result=d;
            }
        }
        return result;
    }
    static void setSection(Device d,int role){
        var state=d.getBlockState();
        if(state.getValue(Chassis.VTowerCasing.SECTION)!=role)
            d.server().setBlock(d.getBlockPos(),state.setValue(Chassis.VTowerCasing.SECTION,role),2);
    }
    static void checkSection(Device part){
        int section=part.getBlockState().getValue(Chassis.VTowerCasing.SECTION);
        if(section==0)return;
        for(var s:LAYOUTS){
            int n=section-1-s.offset;
            if(n<0||n>=s.w*s.depth*s.h)continue;
            int x=n%s.w,z=n/s.w%s.depth,y=n/(s.w*s.depth);
            var pos=origin(part,s,x,z,y);
            if(part.server().hasChunkAt(pos)&&part.server().getBlockEntity(pos) instanceof Device d&&d.is(s.id)
                &&d.owner.equals(part.owner)&&front(d)==front(part)&&formed(d))return;
        }
        setSection(part,0);
    }
    static void visuals(Device d,boolean formed){
        var s=layout(d.kind);var l=d.server();
        for(int y=0;y<s.h;y++)for(int z=0;z<s.depth;z++)for(int x=0;x<s.w;x++){
            if(!CASING.equals(s.expected(x,z,y)))continue;
            var p=at(d,s,x,z,y);
            if(l.hasChunkAt(p)&&l.getBlockEntity(p) instanceof Device n&&n.is(CASING)&&n.owner.equals(d.owner)&&front(n)==front(d)){
                int role=s.section(x,z,y);
                if(formed||n.getBlockState().getValue(Chassis.VTowerCasing.SECTION)==role)setSection(n,formed?role:0);
            }
        }
    }
    static IFluidHandler fluid(Device port,Direction side){
        if(!port.is(MAKEUP)||!rear(port,side))return null;
        return new IFluidHandler(){
            private FluidTank tank(){var d=controller(port);return d==null?null:d.thermal.tanks[0];}
            public int getTanks(){return 1;}
            public FluidStack getFluidInTank(int i){var t=tank();return i==0&&t!=null?t.getFluid():FluidStack.EMPTY;}
            public int getTankCapacity(int i){var t=tank();return i==0&&t!=null?t.getCapacity():0;}
            public boolean isFluidValid(int i,FluidStack f){var t=tank();return i==0&&t!=null&&t.isFluidValid(f);}
            public int fill(FluidStack f,FluidAction a){var t=tank();return t==null?0:t.fill(f,a);}
            public FluidStack drain(int n,FluidAction a){return FluidStack.EMPTY;}
            public FluidStack drain(FluidStack f,FluidAction a){return FluidStack.EMPTY;}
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
    // Experimental calibration: 2 mB/s per 3 heat units. Never circulate without a valid bank.
    static int flowDemand(int heat){return (int)((2L*heat+2)/3);}
    static int heatSupply(int flow){return flow*3/2;}
    static void tick(Device d,ThermalProcess t){
        var s=layout(d.kind);
        boolean formed=formed(d);
        visuals(d,formed);
        t.circulated=0;t.production=0;
        if(!formed){t.status="Torre incompleta";return;}
        if(!t.enabled){t.status="Desligada";return;}
        if(d.power.getEnergyStored()==0){t.status="Falta energia";return;}
        var port=(Device)d.server().getBlockEntity(at(d,s,s.mid(),s.depth-1,0));
        var reading=ThermalGrid.read(port,false);
        int rate=s.rate*(t.mode==0?4:t.mode)/4;
        boolean connected=reading.v8Connected()&&reading.total()>0;
        int demand=connected?Math.min(rate,flowDemand(reading.total())):0;
        var limits=new dev.nexusstorage.core.Pg25Loop.Limits(s.tank(),demand,rate,rate);
        var result=t.circuit.advance(limits,t.tanks[0],connected,true,1);
        t.circulated=result.circulated();t.production=result.compressed();
        t.status=!connected?"Sem circuito":t.circulated==0?"Falta fluido":"Resfriando";
    }
}
