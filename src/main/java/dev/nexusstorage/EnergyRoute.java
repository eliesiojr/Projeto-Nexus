package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

// One shared input budget per cable block and server tick, including external FE sources.
final class EnergyRoute implements IEnergyStorage {
    final Device source;
    long tick=Long.MIN_VALUE;
    int used;
    EnergyRoute(Device d){source=d;}
    static int rate(ItemStack s){
        if(s.isEmpty())return 0;
        return switch(Guide.key(s.getItem())){
            case "energy_card_1"->3200;case "energy_card_2"->51200;
            case "energy_card_3"->409600;case "energy_card_4"->3276800;default->0;
        };
    }
    int remaining(long time){
        return Math.max(0,(source.is("generator")?100:rate(source.module))-(tick==time?used:0));
    }
    record Route(Device target,List<Device> path,int limit){}
    private Route cached;
    private long expires;
    Route find(boolean budget){
        if(source.isRemoved() || !(source.getLevel() instanceof net.minecraft.server.level.ServerLevel level))return null;
        long t=level.getGameTime();
        if(!source.is("generator") && rate(source.module)==0)return null;
        if(t<expires){
            if(cached==null)return null;
            boolean valid=!cached.target.isRemoved() && level.hasChunkAt(cached.target.getBlockPos());
            for(int i=0;valid && i<cached.path.size();i++){
                var d=cached.path.get(i);
                if(d.isRemoved() || !level.hasChunkAt(d.getBlockPos()) || (!d.is("generator") && rate(d.module)==0)){
                    valid=false;break;
                }
            }
            if(valid)return cached;
        }
        cached=discover(false);
        expires=t+(cached==null?5:20);
        return cached;
    }
    Route discover(boolean budget){
        if(source.isRemoved() || !(source.getLevel() instanceof net.minecraft.server.level.ServerLevel level))return null;
        long time=level.getGameTime();
        var parent=new HashMap<Device,Device>();
        var q=new ArrayDeque<Device>();
        q.add(source);parent.put(source,null);
        while(!q.isEmpty() && parent.size()<=512){
            var d=q.remove();
            if(d.source()){
                int limit=Integer.MAX_VALUE;
                var path=new ArrayList<Device>();
                for(var p=parent.get(d);p!=null;p=parent.get(p)){
                    path.add(p);
                    limit=Math.min(limit,budget?p.energy.remaining(time):p.is("generator")?100:rate(p.module));
                }
                return new Route(d,path,limit);
            }
            if(!d.is("generator") && (budget?d.energy.remaining(time):rate(d.module))<=0)continue;
            for(var dir:Direction.values()){
                var pos=d.getBlockPos().relative(dir);
                if(!level.hasChunkAt(pos) || !(level.getBlockEntity(pos) instanceof Device n)
                    || n.isRemoved() || parent.containsKey(n) || !source.owner.equals(n.owner)
                    || (n.cable()==0 && !n.source()))continue;
                parent.put(n,d);q.add(n);
            }
        }
        return null;
    }
    public int receiveEnergy(int amount,boolean simulate){
        if(amount<=0)return 0;
        var r=find(true);if(r==null)return 0;
        if(r.target.power.getEnergyStored()>=r.target.power.getMaxEnergyStored())return 0;
        long time=source.server().getGameTime();
        int offered=amount;
        for(int i=0;i<r.path.size();i++){
            offered=Math.min(offered,r.path.get(i).energy.remaining(time));
            if(offered<=0)return 0;
        }
        int accepted=r.target.power.receiveEnergy(offered,simulate);
        if(!simulate && accepted>0){
            long t=source.server().getGameTime();
            for(int i=0;i<r.path.size();i++){
                var d=r.path.get(i);
                var e=d.energy;
                if(e.tick!=t){e.tick=t;e.used=0;}
                e.used+=accepted;
            }
        }
        return accepted;
    }
    public int extractEnergy(int n,boolean simulate){return 0;}
    public int getEnergyStored(){return 0;}
    public int getMaxEnergyStored(){return rate(source.module);}
    public boolean canExtract(){return false;}
    public boolean canReceive(){return rate(source.module)>0;}
}
