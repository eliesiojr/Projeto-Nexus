package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.Direction;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import dev.nexusstorage.core.*;

/** Builds one deterministic distribution tree per physical DATA port. */
final class DataRoutes {
    private record Line(Device server,Device first,int port){}
    private record Step(Device node,Step parent,Line line,boolean switched){}
    private final Grid g;
    private final Map<Line,Integer> ports=new HashMap<>();
    private final Map<Device,Integer> budgets=new HashMap<>();
    private final Set<Device> backbone=new HashSet<>();
    private final Set<Device> linked=new HashSet<>();
    private final Map<Device,List<Step>> candidates=new HashMap<>();
    private final List<Device> servers;
    DataRoutes(Grid grid){
        g=grid;
        servers=g.nodes.stream().filter(d->d.is("server_rack")).sorted(Comparator.comparing(Device::getBlockPos)).toList();
    }
    private boolean link(Device hub,Direction dir,ClusterLinks registry){
        var prev=hub;var cur=ServerRack.neighbor(hub,dir);
        if(cur==null || !g.links.get(hub).contains(cur))return true;
        var path=new ArrayList<ClusterLinks.Section>();
        while(cur.cable()>=128){
            if(!backbone.add(cur) || path.size()>=128)return false;
            path.add(ClusterLinks.Section.FIBER);
            var ns=g.links.get(cur);
            if(ns.size()==1 && ns.contains(prev))return true; // empty arm after a rack was detached
            if(ns.size()!=2 || !ns.contains(prev))return false;
            var next=ns.get(0)==prev?ns.get(1):ns.get(0);
            prev=cur;cur=next;
        }
        if(!cur.is("server_rack") || Cabinet.linkNeighbor(cur)!=prev || !linked.add(cur))return false;
        return registry.connect(new ClusterLinks.Endpoint(hub.identity,ClusterLinks.Socket.CENTRAL_LINK,dir.get2DDataValue()+1),
            new ClusterLinks.Endpoint(cur.identity,ClusterLinks.Socket.SERVER_LINK,1),path)==ClusterLinks.Result.CONNECTED;
    }
    private void fail(String error){g.controller=null;g.error=error;g.capacity=0;}
    void route(){
        var hubs=g.nodes.stream().filter(d->d.is("link_hub")).toList();
        if(servers.isEmpty()){
            if(!hubs.isEmpty() || g.controller==null){fail("Falta servidor LINK");return;}
            budgets.put(g.controller,16);
        }else{
            if(g.controller!=null || hubs.size()>1 || servers.size()>4){fail("Controladores incompatíveis");return;}
            if(hubs.size()==1){
                var hub=hubs.getFirst();var registry=new ClusterLinks();
                for(var dir:Direction.Plane.HORIZONTAL)if(!link(hub,dir,registry)){fail("LINK requer fibra sem ramificações");return;}
                if(linked.size()!=servers.size()){fail("Conecte cada servidor à central LINK");return;}
                g.active.add(hub);g.active.addAll(backbone);
            }else if(servers.size()!=1){fail("Use uma central LINK");return;}
            for(var s:servers){
                var top=Cabinet.linkNeighbor(s);
                if(top!=null && g.links.get(s).contains(top) && !backbone.contains(top)){fail("LINK incompleto");return;}
                if(s.running && Cabinet.formed(s) && ServerRack.capacity(s)>0)budgets.put(s,ServerRack.capacity(s));
            }
            if(budgets.isEmpty()){fail("Servidor sem hardware, energia ou refrigeração");return;}
            g.controller=servers.stream().filter(budgets::containsKey).findFirst().orElseThrow();
        }
        g.capacity=Network.cluster(new ArrayList<>(budgets.values()));
        var queue=new ArrayDeque<Step>();
        var visited=new HashSet<Device>();
        var sources=budgets.keySet().stream().sorted(Comparator.comparing(Device::getBlockPos)).toList();
        for(var s:sources){
            g.active.add(s);
            int port=s.is("controller")?16:ServerRack.PORT[ServerRack.tier(s,3)];
            for(var first:g.links.get(s))if(!backbone.contains(first))
                queue.add(new Step(first,null,new Line(s,first,port),false));
        }
        while(!queue.isEmpty()){
            var step=queue.remove();var d=step.node;
            if(d.is("server_rack") || d.is("controller") || d.is("link_hub") || backbone.contains(d))continue;
            boolean sw=d.is("data_switch");
            if(sw){
                var input=d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
                var upstream=ServerRack.neighbor(d,input);
                if(upstream!=null&&step.parent==null&&step.line.server.is("server_rack"))
                    upstream=Cabinet.networkHead(upstream,input.getOpposite());
                if(step.switched || upstream!=(step.parent==null?step.line.server:step.parent.node))continue;
            }
            if(d.cable()>0 || sw){
                if(!visited.add(d))continue;
                g.active.add(d);
            }else{
                if(d.channels()==0)g.active.add(d);
                else candidates.computeIfAbsent(d,x->new ArrayList<>()).add(step);
                if(!d.is("provider") && !(d.drive()&&Cabinet.root(d)) && !WirelessTerminal.host(d))continue;
            }
            for(var n:g.links.get(d)){
                if(WirelessTerminal.host(d) && !WirelessTerminal.attached(d,n))continue;
                if((d.drive() && (!n.drive()||Cabinet.head(n)!=d)) || visited.contains(n) || (d.is("provider") && !n.is("fabricator")))continue;
                queue.add(new Step(n,step,step.line,sw || step.switched));
            }
        }
        candidates.keySet().stream().sorted(Comparator.comparing(Device::getBlockPos)).forEach(d->{
            for(var route:candidates.get(d))if(reserve(route,d.channels())){g.active.add(d);break;}
        });
    }
    private boolean reserve(Step step,int cost){
        var line=step.line;var server=line.server;
        if(g.loads.getOrDefault(server,0)+cost>budgets.get(server) || ports.getOrDefault(line,0)+cost>line.port)return false;
        for(var p=step.parent;p!=null;p=p.parent){
            int cap=p.node.is("data_switch")?512:p.node.cable();
            if(cap>0 && g.loads.getOrDefault(p.node,0)+cost>cap)return false;
        }
        ports.merge(line,cost,Integer::sum);g.loads.merge(server,cost,Integer::sum);g.used+=cost;
        for(var p=step.parent;p!=null;p=p.parent)
            if(p.node.cable()>0 || p.node.is("data_switch"))g.loads.merge(p.node,cost,Integer::sum);
        return true;
    }
}
