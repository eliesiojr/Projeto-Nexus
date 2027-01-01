package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.Direction;


import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static dev.nexusstorage.ServerRack.neighbor;

/** One sealed feed per bank. Server thread only, no chunk tickets or per-pipe tickers. */
final class ThermalGrid {
    record Reading(int heat,int supply,int total,int capacity,int bonus,int racks,int mb,String state) {}
    private static final int LIMIT=256;
    private final Set<Device> seen=new LinkedHashSet<>();
    private final Deque<Device> pending=new ArrayDeque<>();
    private final Map<Device,Integer> base=new LinkedHashMap<>();
    private final Map<Device,Set<Device>> rows=new HashMap<>();
    private final Map<Device,Reading> result=new HashMap<>();
    private int pumps,radiators,plants,rate,mb,liters;
    private boolean overflow;

    static boolean plantPart(Device n){
        return n!=null && (n.is("cooling_plant")||n.is("pump")||n.is("radiator"));
    }
    private void add(Device d){
        if(d==null||seen.contains(d))return;
        if(seen.size()>=LIMIT){overflow=true;return;}
        seen.add(d);pending.add(d);
    }
    private void rack(Device d){
        var facing=d.getBlockState().getValue(HORIZONTAL_FACING);
        var parts=new ArrayList<Device>();parts.add(d);Cabinet.attach(d,parts);
        int heat=ServerRack.draw(d);
        var adjacent=new HashSet<Device>();
        for(var part:parts){
            if(part.is("compute_shelf"))heat+=8;
            if(part.drive())heat+=(Integer.bitCount(part.visibleBays)+3)/4;
            for(var side:List.of(facing.getClockWise(),facing.getCounterClockWise())){
                var n=neighbor(part,side);
                if(n==null || n.getBlockPos().getY()!=d.getBlockPos().getY() || (!Cabinet.root(n)&&!Cabinet.shelf(n)))continue;
                var head=Cabinet.head(n);
                if(head!=null && head!=d && head.is("server_rack")
                    && head.getBlockPos().getY()==d.getBlockPos().getY()
                    && head.getBlockState().getValue(HORIZONTAL_FACING)==facing){
                    adjacent.add(head);add(head);
                }
            }
        }
        rows.put(d,adjacent);
        base.put(d,ServerRack.capacity(d)>0?heat:0);
        for(var dir:List.of(Direction.UP,Direction.DOWN,facing.getOpposite())){
            var pipe=neighbor(dir==Direction.DOWN?Cabinet.bottom(d):d,dir);
            if(pipe!=null && pipe.is("coolant_pipe"))add(pipe);
        }
    }
    private void plumbing(Device d){
        if(d.is("pump"))pumps++;
        if(d.is("radiator"))radiators++;
        if(d.is("cooling_plant")){plants++;rate=d.thermal.rate();mb=d.thermal.out().getFluidAmount();liters=mb/1000;}
        for(var dir:Direction.values()){
            Device n=neighbor(d,dir);
            if(n==null)continue;
            if(plantPart(d)&&plantPart(n)){add(n);continue;}
            if(n.is("coolant_pipe") && (d.is("cooling_plant")||d.is("coolant_pipe"))){add(n);continue;}
            if(!d.is("coolant_pipe"))continue;
            if(n.is("cooling_plant"))add(n);
            if(n.is("server_rack") && (dir.getAxis().isVertical()||dir==n.getBlockState().getValue(HORIZONTAL_FACING)))add(n);
            if(dir==Direction.UP && Cabinet.shelf(n)){
                var head=Cabinet.head(n);
                if(head!=null && head.is("server_rack") && Cabinet.bottom(head)==n)add(head);
            }
        }
    }
    private void scan(Device start){
        add(start);
        while(!pending.isEmpty()){
            Device d=pending.remove();
            if(d.is("server_rack"))rack(d);else plumbing(d);
        }
        Map<Device,Integer> bonus=new HashMap<>();
        for(var root:base.keySet()){
            if(bonus.containsKey(root))continue;
            Set<Device> row=new HashSet<>();
            pending.add(root);
            while(!pending.isEmpty()){
                var n=pending.remove();
                if(row.add(n))pending.addAll(rows.getOrDefault(n,Set.of()));
            }
            int count=(int)row.stream().filter(n->base.getOrDefault(n,0)>0).count();
            for(var n:row)bonus.put(n,Math.clamp((count-1)*15,0,75));
        }
        base.replaceAll((d,h)->(h*(100+bonus.get(d))+99)/100);
        int demand=base.values().stream().mapToInt(Integer::intValue).sum();
        int capacity=overflow||plants!=1?0:rate*Math.min(liters,Math.min(pumps*4,radiators));
        String state=overflow?"Limite de 256 blocos":plants==0?"Sem central":plants>1?"Separe as centrais":
            liters==0?"Insira água desmineralizada ou refrigerante":pumps==0?"Falta bomba":radiators==0?"Falta radiador":
            base.isEmpty()?"Conecte o tubo ao rack":capacity<demand?"Sobrecarga":"Estável";
        for(var d:seen){
            int heat=base.getOrDefault(d,0);
            int supply=demand==0?0:(int)((long)capacity*heat/demand);
            result.put(d,new Reading(heat,supply,demand,capacity,bonus.getOrDefault(d,0),base.size(),plants==1?mb:0,state));
        }
    }
    static Reading read(Device d,boolean service){
        long tick=d.server().getGameTime();
        if(service && d.thermalTick==tick && d.thermalReading!=null)return d.thermalReading;
        var net=new ThermalGrid();net.scan(d);
        if(service && !net.overflow)for(var rack:net.base.keySet()){
            rack.thermalTick=tick;rack.thermalReading=net.result.get(rack);
        }
        return net.result.get(d);
    }
}
