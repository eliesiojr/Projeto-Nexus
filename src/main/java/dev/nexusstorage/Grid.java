package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

final class Grid {
    final ServerLevel level;
    final Storage store;
    final Set<Device> nodes=new LinkedHashSet<>(),active=new LinkedHashSet<>();
    final Map<Device,Integer> loads=new HashMap<>();
    Device controller;
    int used,capacity=16;
    String error="Controlador ausente";
    Grid(Device start){level=start.server();store=Storage.get(level);}

    // Only accessed on the server thread. No static references to levels or block entities.
    static long generation;
    static void invalidate(){generation++;}
    private final long version=generation;
    private long expires;
    private final FaceEnergy faceEnergy=new FaceEnergy();
    private final List<Device> drives=new ArrayList<>(),workers=new ArrayList<>();
    final Map<Device,List<Device>> links=new IdentityHashMap<>();
    private UUID owner;
    private int[] costs;
    private boolean boundary;
    private boolean reusable(Device start){
        if(version!=generation || start.getLevel()!=level || store.locked ||
                level.getGameTime()>=expires || store!=Storage.get(level))return false;
        int i=0;
        for(var d:nodes)if(d.isRemoved() || !owner.equals(d.owner) || costs[i++]!=d.channels())return false;
        return true;
    }
    static Grid scan(Device start){
        Grid prior=start.cached==null?null:start.cached.get();
        if(prior!=null && prior.reusable(start))return prior;
        if(prior!=null && prior.version==generation && prior.level.getGameTime()<prior.expires)invalidate();
        Grid g=new Grid(start);
        if(g.store.locked){g.error="Arquivo de SSDs ilegível. Verifique o log.";return g;}
        Deque<Device> queue=new ArrayDeque<>();
        queue.add(start);
        while(!queue.isEmpty()){
            Device d=queue.remove();
            if(!g.nodes.add(d))continue;
            if(g.nodes.size()>16384){g.controller=null;g.error="Rede acima de 16.384 blocos";return g;}
            if(g.nodes.size()>512 && g.controller!=null){g.controller=null;g.error="Rede acima de 512 blocos";return g;}
            if(d.is("controller")){
                if(g.controller!=null){g.controller=null;g.error="Separe os controladores compactos";return g;}
                g.controller=d;
            }
            var adjacent=g.neighbors(d);g.links.put(d,adjacent);
            for(Device other:adjacent) if(!g.nodes.contains(other))queue.add(other);
        }
        if(g.controller!=null && g.nodes.size()>512){g.controller=null;g.error="Rede acima de 512 blocos";return g;}
        if(g.nodes.stream().anyMatch(d->d.is("server_rack") || d.is("link_hub") || d.is("data_switch"))){
            new DataRoutes(g).route();
            if(g.controller==null)return g;
        }else{
            if(g.controller==null)return g;
            g.active.add(g.controller);
            // Use stable positions for tie breaking, and search only routes with spare capacity.
            g.nodes.stream().sorted(Comparator.comparing(Device::getBlockPos)).forEach(g::assign);
        }
        g.links.clear();
        for(var d:g.active){
            g.faceEnergy.add(d);
            if(d.drive())g.drives.add(d);
            if(Automation.device(d)||d.compute() || d.is("importer") || d.is("exporter"))g.workers.add(d);
        }
        g.drives.sort(Comparator.comparingInt((Device d)->d.priority).reversed());
        if(!g.boundary){
            g.owner=start.owner;
            g.costs=g.nodes.stream().mapToInt(Device::channels).toArray();
            g.expires=g.level.getGameTime()+100;
            var ref=new java.lang.ref.WeakReference<>(g);
            for(var d:g.nodes)d.cached=ref;
        }
        return g;
    }

    private List<Device> neighbors(Device d){
        List<Device> found=new ArrayList<>();
        if(Cabinet.shelf(d)){
            var head=Cabinet.head(d);
            if(head!=null)found.add(head);
            return found;
        }
        Cabinet.attach(d,found);
        if(d.is("server_rack")){
            if(!Cabinet.formed(d))return found;
            for(var part:List.copyOf(found))external(d,part,found);
        }
        external(d,d,found);
        return found;
    }
    private void external(Device d,Device part,List<Device> found){
        boolean server=d.is("server_rack");
        int port=server?Cabinet.netPort(part):0;
        if(server&&port!=Cabinet.DATA&&Cabinet.psuSlot(port)!=1)return;
        for(Direction dir:Direction.values()){
            if(server&&!Cabinet.socket(port,part.getBlockState().getValue(HORIZONTAL_FACING),dir))continue;
            BlockPos p=part.getBlockPos().relative(dir);
            if(!level.hasChunkAt(p) || !(level.getBlockEntity(p) instanceof Device n)
                    || n.isRemoved())continue;
            if(!d.owner.equals(n.owner)){boundary=true;continue;}
            if(Cabinet.shelf(n)||n.is("server_rack")){
                if(server)continue;
                var root=Cabinet.networkHead(n,dir.getOpposite());
                if(root==null||Cabinet.netPort(n)!=Cabinet.DATA&&d.cable()==0)continue;
                n=root;
            }
            if(server&&port!=Cabinet.DATA&&n.cable()==0)continue;
            if(!d.portAllows(dir,n)||!n.portAllows(dir.getOpposite(),d)||Cabinet.separate(d,n))continue;
            if((d.is("fabricator")&&n.faceProvider()&&!n.serves(d.getBlockPos())) ||
               (n.is("fabricator")&&d.faceProvider()&&!d.serves(n.getBlockPos())))continue;
            if(ServerRack.coolingPart(d) || ServerRack.coolingPart(n))continue;
            if((d.is("link_hub") || n.is("link_hub")) && dir.getAxis().isVertical())continue;
            if(WirelessTerminal.attached(d,n)||WirelessTerminal.attached(n,d)||d.cable()>0 || n.cable()>0 || d.source() || n.source() || d.is("data_switch") || n.is("data_switch") ||
                (d.is("provider")&&n.is("fabricator")) || (n.is("provider")&&d.is("fabricator")))
                found.add(n);
        }
    }

    private void assign(Device device){
        int cost=device.channels();
        if(cost==0){active.add(device);return;}
        if(used+cost>16)return;
        var parent=new HashMap<Device,Device>();
        var queue=new ArrayDeque<Device>();
        queue.add(device);
        parent.put(device,null);
        while(!queue.isEmpty()){
            Device d=queue.remove();
            if(d==controller){
                used+=cost;
                active.add(device);
                for(Device part=parent.get(d);part!=null;part=parent.get(part))
                    if(part.cable()>0)loads.merge(part,cost,Integer::sum);
                return;
            }
            for(var n:links.get(d)){
                if(parent.containsKey(n))continue;
                if(n!=controller && !(d==device && WirelessTerminal.attached(n,d)) && !(device.drive() && d==device && n.drive() && Cabinet.head(device)==n) && !(n.is("provider") && d==device && d.is("fabricator")) &&
                        (n.cable()==0 || loads.getOrDefault(n,0)+cost>n.cable()))continue;
                parent.put(n,d);queue.add(n);
            }
        }
    }
    boolean online(Device d){
        return controller!=null && active.contains(d) && controller.activeUntil>=level.getGameTime();
    }
    String reason(Device d){
        if(controller==null)return error;
        if(!active.contains(d))return "Sem rota livre · requer "+d.channels()+" canais";
        return (online(d)?"Ativa":"Falta energia")+" · "+used+"/"+capacity+" canais · "+controller.power.getEnergyStored()+" FE"+
            (d.cable()>0?" · cabo "+loads.getOrDefault(d,0)+"/"+d.cable():"");
    }
    List<Storage.Disk> disks(){
        var disks=new ArrayList<Storage.Disk>();
        for(var d:drives)if(online(d))
            for(int i=0;i<8;i++){
                var disk=store.mounted(d,i);
                if(disk!=null){disk.routingPriority=d.priority;disks.add(disk);}
            }
        return disks;
    }
    static int add(List<Storage.Disk> disks,ItemStack item,ServerLevel level,boolean simulate){
        if(item.isEmpty() || Nexus.tier(item)>=0)return 0;
        Storage.Entry entry=Storage.encode(item,level);
        // All callers use disks() or order-preserving forks: equal drive priorities are contiguous.
        // Prefer matching partitions, then higher priority, then existing variants within a tie.
        for(boolean partitioned:new boolean[]{true,false}){
            for(int from=0;from<disks.size();){
                int to=from+1;
                while(to<disks.size()&&disks.get(to).routingPriority==disks.get(from).routingPriority)to++;
                for(boolean existing:new boolean[]{true,false})for(int i=from;i<to;i++){
                    var d=disks.get(i);
                    if(partitioned?d.partition==null||!d.partition.equals(entry.raw):d.partition!=null)continue;
                    if((d.find(item)!=null)!=existing)continue;
                    long n=simulate?d.fit(item,entry.count):d.put(entry);
                    entry.count-=n;
                    if(entry.count==0)return item.getCount();
                }
                from=to;
            }
        }
        return item.getCount()-(int)entry.count;
    }
    int deposit(ItemStack item){
        int n=add(disks(),item,level,false);
        if(n>0)store.setDirty();
        return n;
    }
    IItemHandler handler(Device d){
        var p=d.getBlockPos().relative(d.face);
        if(!level.hasChunkAt(p)||level.getBlockEntity(p) instanceof Device)return null;
        return level.getCapability(Capabilities.ItemHandler.BLOCK,p,d.face.getOpposite());
    }
    void automate(){automate(true);}
    void automate(boolean includeCrafting){runWorkers(includeCrafting,false);}
    void runWorkers(boolean includeCrafting,boolean scheduled){
        faceEnergy.run(this);
        for(var d:workers){
            if(scheduled && d.lastAutomation==level.getGameTime())continue;
            if(scheduled)d.lastAutomation=level.getGameTime();
            if(d.requireSignal&&!level.hasNeighborSignal(d.getBlockPos()))continue;
            if(Automation.device(d)){Automation.run(this,d);continue;}
            if(includeCrafting && d.readyForCraft()) Manufacturing.tick(this,d);
            if(!d.is("importer") && !d.is("exporter"))continue;
            if(d.is("importer") && !d.module.isEmpty()){
                int moved=deposit(d.module);
                if(moved>0){d.module.shrink(moved);d.setChanged();}
                continue;
            }
            // Share only within a synchronous export attempt, never across ticks or buses.
            List<Storage.Disk> sources=null;
            int tried=0;
            int cap=d.capacity();
            for(int j=0;j<cap;j++){
                int k=(j+d.nextFilter)%cap;
                if(d.filters[k].isEmpty())continue;
                tried++;
                // Bound inventory scans when many requested resources are unavailable.
                if(d.kinds[k]==0 && sources==null && d.is("exporter"))sources=disks();
                if((d.kinds[k]==0?moveItem(d,d.filters[k],sources):ResourceBus.move(this,d,k)) || tried>=9){
                    d.nextFilter=(k+1)%cap;break;
                }
            }
            if(tried==0 && d.is("importer") && FaceEnergy.rate(d)==0)moveItem(d,ItemStack.EMPTY,null);
        }
    }
    private boolean moveItem(Device d,ItemStack filter,List<Storage.Disk> sources){
        var h=handler(d);
        if(h==null)return false;
        int budget=d.itemRate(),left=budget;
        if(d.is("importer")){
            if(store.pending(d.owner)>=54)return false;
            for(int i=0;i<h.getSlots() && left>0;i++){
                var item=h.extractItem(i,Math.min(64,left),true);
                if(item.isEmpty() || (!filter.isEmpty() && !ItemStack.isSameItemSameComponents(item,filter)))continue;
                int n=add(disks(),item,level,true);
                if(n<=0)continue;
                d.module=h.extractItem(i,n,false);
                if(d.module.isEmpty())continue;
                int received=d.module.getCount();
                d.module.shrink(deposit(d.module));d.setChanged();
                left-=received;
                if(!d.module.isEmpty())break;
            }
        }else for(var disk:sources){
            while(left>0){
                var entry=disk.find(filter);
                if(entry==null)break;
                var offer=entry.sample.copyWithCount((int)Math.min(entry.count,Math.min(left,entry.sample.getMaxStackSize())));
                int sent=offer.getCount()-net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h,offer.copy(),false).getCount();
                if(sent<=0)return left<budget;
                disk.take(entry,sent);store.setDirty();left-=sent;
            }
            if(left==0)break;
        }
        return left<budget;
    }
}
