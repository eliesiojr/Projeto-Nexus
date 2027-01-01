package dev.nexusstorage;

import java.util.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Direct FE transfer on the server thread. No energy is created by a card. */
final class FaceEnergy {
    private final List<Device> inputs=new ArrayList<>(),outputs=new ArrayList<>();
    private boolean transferring;
    static int rate(Device d){return d.upgrades.length==7?EnergyRoute.rate(d.upgrades[6]):0;}
    static boolean output(Device d){return d.is("provider")||d.is("exporter")||d.is("external")&&d.energyOut;}
    void add(Device d){
        if(rate(d)>0)(output(d)?outputs:inputs).add(d);
    }
    private static IEnergyStorage target(Device d,net.minecraft.core.Direction side){
        var pos=d.getBlockPos().relative(side);
        if(!d.server().hasChunkAt(pos)||d.server().getBlockEntity(pos) instanceof Device)return null;
        return d.server().getCapability(Capabilities.EnergyStorage.BLOCK,pos,side.getOpposite());
    }
    private static int remaining(Device d,long t){
        if(d.energy.tick!=t){d.energy.tick=t;d.energy.used=0;}
        return d.isRemoved()||d.requireSignal&&!d.server().hasNeighborSignal(d.getBlockPos())?0:Math.max(0,rate(d)-d.energy.used);
    }
    void run(Grid g){
        if(transferring||inputs.isEmpty()||outputs.isEmpty()||g.controller==null||!g.online(g.controller))return;
        transferring=true;
        try{
            long tick=g.level.getGameTime();
            int attempts=0;
            for(int i=0;i<outputs.size();i++){
                var out=outputs.get(Math.floorMod(tick+i,outputs.size()));
                if(remaining(out,tick)==0)continue;
                var sides=net.minecraft.core.Direction.values();
                for(int f=0;f<(out.is("provider")&&!out.faceProvider()?6:1);f++){
                var side=out.is("provider")&&!out.faceProvider()?sides[Math.floorMod(tick+f,6)]:out.face;
                var dest=target(out,side);
                if(dest==null||!dest.canReceive())continue;
                for(int j=0;j<inputs.size();j++){
                    if(++attempts>256)return;
                    var in=inputs.get(Math.floorMod(tick+j,inputs.size()));
                    int limit=Math.min(remaining(in,tick),remaining(out,tick));
                    if(limit<=0||in.getBlockPos().relative(in.face).equals(out.getBlockPos().relative(side)))continue;
                    var src=target(in,in.face);
                    if(src==dest||src==null||!src.canExtract())continue;
                    int sent=transfer(src,dest,limit);
                    in.energy.used+=sent;out.energy.used+=sent;
                    if(remaining(out,tick)==0)break;
                }
                if(remaining(out,tick)==0)break;
                }
            }
        }finally{transferring=false;}
    }
    static int transfer(IEnergyStorage src,IEnergyStorage dest,int limit){
        int offer=Math.clamp(src.extractEnergy(limit,true),0,limit);
        if(offer==0)return 0;
        int requested=Math.clamp(dest.receiveEnergy(offer,true),0,offer);
        if(requested==0)return 0;
        int extracted=src.extractEnergy(requested,false);
        if(extracted<=0)return 0;
        int accepted=dest.receiveEnergy(extracted,false);
        if(accepted<extracted && src.canReceive())src.receiveEnergy(extracted-accepted,false);
        return extracted;
    }
}
