package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

/** The client sends intents and indices. The server owns every stack, recipe and destination. */
final class TerminalMenu extends AbstractContainerMenu {
    static final int STOCK=0,BENCH=1,PATTERNS=2,QUEUE=3,GENERATOR=4,RECOVERY=5,TANKS=6,BUS=7,ANALYZER=8;
    static final int TAB=0,PAGE=1,PAGES=2,REV=3,SELECT=4,MODE=5,INSTALLED=6,LINKS=7,CHANNELS=8,PAUSED=9,ALTS=10;
    static final int HEIGHT=16+75*5;
    static final int ROUTE=HEIGHT+3;
    final PatternRoute routes=new PatternRoute();
    final SimpleContainerData state=new SimpleContainerData(ROUTE+PatternRoute.SIZE);
    private static final class DisplaySlot extends Slot {
        DisplaySlot(net.minecraft.world.Container container,int index){super(container,index,0,0);}
        @Override public boolean isActive(){return false;}
        @Override public boolean mayPlace(ItemStack stack){return false;}
        @Override public boolean mayPickup(Player player){return false;}
    }
    boolean preferencesOpen,frozen;
    static final int EXPANDED=HEIGHT+1,RESOURCES=HEIGHT+2;
    private List<Device> machines=List.of();
    private List<Reservoir.Port> ports=List.of();
    private Device selectedProvider;
    private final SimpleContainer display=new SimpleContainer(96);
    private final Device host;
    private final ServerPlayer user;
    private final CraftingContainer bench=new TransientCraftingContainer(this,3,3);
    private final ResultContainer result=new ResultContainer();
    private final ResultSlot output;
    private record Row(ItemStack item,long n,String id,Device device,int slot,Storage.Disk disk,Storage.Entry entry){}
    private List<Row> rows=List.of();
    private final Deque<String> trail=new ArrayDeque<>();
    private Map<Item,List<String>> recipes;
    private final ItemStack[] ghosts=new ItemStack[9];
    private boolean manualPattern,process;
    private int editor;
    private List<String> variants=List.of();
    private ItemStack expected=ItemStack.EMPTY;
    private net.minecraft.resources.ResourceLocation chemical;
    private int dose,volume;
    private net.minecraft.resources.ResourceLocation fluid;
    private final ItemStack[] extra={ItemStack.EMPTY,ItemStack.EMPTY};
    private int parentPage;
    private String detail="",query="",notice="";
    private int stockFilter,sort,origin,lines=3;
    private boolean reverse,pin,notifyDone,returnNetwork;
    private int page,tab,activeRow=-1;
    private long lastRefresh=-100,lastAction=-100;
    private int burst;
    private Device originalProvider;
    private String originalId="";
    private int originalSlot;
    TerminalMenu(int id,Inventory inv){this(id,inv,null,false);}
    TerminalMenu(int id,Inventory inv,Device host,boolean patterns){this(id,inv,host,patterns,false);}
    TerminalMenu(int id,Inventory inv,Device host,boolean patterns,boolean analyzer){
        super(Nexus.TERMINAL.get(),id);
        this.host=host;
        user=host==null?null:(ServerPlayer)inv.player;
        tab=analyzer?ANALYZER:host!=null && host.is("generator")?GENERATOR:ResourceBus.isBus(host)?BUS:patterns?PATTERNS:STOCK;
        Arrays.fill(ghosts,ItemStack.EMPTY);
        for(int i=0;i<40;i++)addSlot(new DisplaySlot(display,i));
        for(int i=0;i<36;i++)addSlot(new Slot(inv,(i+9)%36,8+i%9*18,138+i/9*18+(i>=27?2:0)){@Override public boolean isActive(){return !preferencesOpen;}});
        for(int i=40;i<58;i++)addSlot(new DisplaySlot(display,i));
        for(int i=0;i<9;i++)addSlot(new Slot(bench,i,186+i%3*20,69+i/3*20){
            @Override public boolean isActive(){return !preferencesOpen && val(TAB)==BENCH;}
            @Override public boolean mayPlace(ItemStack stack){return isActive();}
            @Override public boolean mayPickup(Player p){return isActive();}
        });
        output=new ResultSlot(inv.player,bench,result,0,274,89){
            @Override public void onTake(Player player,ItemStack made){
                if(user==null){super.onTake(player,made);return;}
                ItemStack[] before=new ItemStack[9];
                for(int i=0;i<9;i++)before[i]=bench.getItem(i).copyWithCount(1);
                super.onTake(player,made);
                Grid g=Grid.scan(host);
                if(!g.online(host))return;
                var disks=g.disks();
                for(int k=0;k<9;k++)if(!before[k].isEmpty() && bench.getItem(k).isEmpty()){
                    for(var disk:disks){
                        var e=disk.find(before[k]);
                        if(e==null || e.count<1)continue;
                        disk.take(e,1);g.store.setDirty();bench.setItem(k,before[k]);break;
                    }
                }
            }
            @Override public boolean isActive(){return !preferencesOpen && val(TAB)==BENCH;}
            @Override public boolean mayPickup(Player p){return isActive();}
        };
        addSlot(output);
        addSlot(new DisplaySlot(display,58));
        addSlot(new DisplaySlot(display,59));
        for(int i=60;i<96;i++)addSlot(new DisplaySlot(display,i));
        addDataSlots(state);
        if(host!=null)refresh(Grid.scan(host));
    }
    ItemStack item(int i){return getSlot(i).getItem();}
    int val(int i){return state.get(i);}
    long amount(int i){
        long n=0;
        for(int j=3;j>=0;j--)n=(n<<16)|(val(16+5*i+j)&65535L);
        return n;
    }
    boolean craftable(int i){return val(20+5*i)==1;}
    private void label(int i,String text){
        ItemStack icon=new ItemStack(Items.PAPER);
        icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(text));
        display.setItem(i,icon);
    }
    net.minecraft.world.InteractionHand remoteHand;
    @Override public boolean stillValid(Player p){
        if(remoteHand!=null)return p==user && WirelessTerminal.resolve(user,p.getItemInHand(remoteHand))==host;
        return host==null?p.level().isClientSide:p==user && !host.isRemoved() && p.level()==host.getLevel()
            && !p.isSpectator() && host.canOpen(p.getUUID()) && p.distanceToSqr(host.getBlockPos().getCenter())<=64
            && p.level().hasChunkAt(host.getBlockPos()) && p.level().getBlockEntity(host.getBlockPos())==host;
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot source){
        return source.isActive() && source!=output && super.canTakeItemForPickAll(stack,source);
    }
    @Override public boolean canDragTo(Slot slot){return slot.isActive() && slot!=output;}
    @Override public ItemStack quickMoveStack(Player player,int i){
        if(user==null || !stillValid(user))return ItemStack.EMPTY;
        var g=Grid.scan(host);
        if(!g.online(host))return ItemStack.EMPTY;
        Slot slot=getSlot(i);
        if(!slot.isActive() || !slot.hasItem())return ItemStack.EMPTY;
        if(i==103){
            var first=benchOutput(g).copy();
            if(first.isEmpty())return ItemStack.EMPTY;
            for(int k=0;k<Math.max(1,first.getMaxStackSize()/first.getCount());k++){
                var next=benchOutput(g);
                if(!same(first,next) || next.getCount()!=first.getCount())break;
                if(next.isEmpty() || user.getInventory().getFreeSlot()<0)break;
                var made=output.remove(next.getCount());
                output.onTake(user,made);
                user.getInventory().placeItemBackInInventory(made);
            }
        }else if(i>=94){
            var stack=slot.getItem();moveItemStackTo(stack,40,76,false);slot.setChanged();
        }else if(i>=40 && i<76){
            var stack=slot.getItem();stack.shrink(g.deposit(stack));slot.setChanged();
        }
        refresh(g);
        return ItemStack.EMPTY;
    }
    @Override public void clicked(int i,int button,ClickType type,Player p){
        if(!stillValid(p) || val(TAB)==ANALYZER)return;
        if(i==-999){
            if(type!=ClickType.QUICK_CRAFT && type!=ClickType.PICKUP)return;
        }else if(i<0 || i>=slots.size() || !getSlot(i).isActive())return;
        if(user!=null && tab!=GENERATOR && tab!=BUS && !Grid.scan(host).online(host)){user.closeContainer();return;}
        if(type==ClickType.QUICK_MOVE){
            if(tab==GENERATOR && user!=null){if(i>=40 && i<76)fuel(item(i),false);return;}
            if(tab==BUS && user!=null && i>=40 && i<76){for(int k=0;k<host.capacity();k++)if(host.filters[k].isEmpty()){ResourceBus.sample(host,k,item(i),false);break;}refresh(Grid.scan(host));sendAllDataToRemote();return;}
            if(user!=null && i>=0){quickMoveStack(user,i);sendAllDataToRemote();}
            return;
        }
        super.clicked(i,button,type,p);
        if(user!=null && tab==BENCH && (type!=ClickType.QUICK_CRAFT || getQuickcraftHeader(button)==2))
            refresh(Grid.scan(host));
    }
    @Override public void removed(Player p){
        super.removed(p);
        if(user!=null){
            if(returnNetwork && stillValid(user)){
                var g=Grid.scan(host);
                if(g.online(host))storeBench(g);
            }
            clearContainer(user,bench);
        }
    }
    @Override public void broadcastChanges(){
        if(user!=null && !(frozen && tab==STOCK) && user.level().getGameTime()-lastRefresh>=10 && stillValid(user))refresh(Grid.scan(host));
        super.broadcastChanges();
    }
    private void storeBench(Grid g){
        for(int k=0;k<9;k++){
            var stack=bench.getItem(k);
            if(!stack.isEmpty())stack.shrink(g.deposit(stack));
        }
        bench.setChanged();
    }
    private void reset(int next){
        frozen=false;clearGhosts();selectedProvider=null;tab=next;page=0;activeRow=-1;query="";detail="";trail.clear();originalProvider=null;originalId="";
    }
    private static ItemStack product(Grid g,String id){
        var r=Manufacturing.recipe(g,id);
        return r==null?ItemStack.EMPTY:r.getResultItem(g.level.registryAccess()).copy();
    }
    private static boolean same(ItemStack a,ItemStack b){return ItemStack.isSameItemSameComponents(a,b);}
    private Map<Item,List<String>> index(Grid g){
        if(recipes!=null)return recipes;
        var found=new LinkedHashMap<Item,List<String>>();
        var rm=g.level.getRecipeManager();
        rm.getRecipes().stream().filter(h->Manufacturing.supported(h.value()))
            .filter(h->!h.value().isSpecial() && h.value().canCraftInDimensions(3,3))
            .sorted(Comparator.comparing(h->(h.id().getNamespace().equals("nexus")?"0":"1")+h.id()))
            .forEach(h->{
                var out=h.value().getResultItem(g.level.registryAccess());
                if(!out.isEmpty())found.computeIfAbsent(out.getItem(),key->new ArrayList<>()).add(h.id().toString());
            });
        recipes=found;return recipes;
    }
    private List<String> options(Grid g,ItemStack sample){
        return index(g).getOrDefault(sample.getItem(),List.of()).stream().filter(id->same(product(g,id),sample)).toList();
    }
    private List<Row> list(Grid g){
        var all=new ArrayList<Row>();
        if(tab==STOCK || tab==BENCH){
            for(var disk:g.disks())for(var e:disk.entries)if(!e.sample.isEmpty())
                all.add(new Row(e.sample.copyWithCount(1),e.count,"",null,-1,disk,e));
            for(var d:g.active)if(d.is("external")){
                var h=g.handler(d);
                if(h!=null)for(int i=0;i<h.getSlots();i++){
                    var s=h.getStackInSlot(i);
                    if(!s.isEmpty())all.add(new Row(s.copyWithCount(1),s.getCount(),"",d,i,null,null));
                }
            }
        }
        if(tab==STOCK || tab==PATTERNS){
            Map<Item,List<Integer>> byType=new IdentityHashMap<>();
            if(tab==STOCK)for(int i=0;i<all.size();i++)
                byType.computeIfAbsent(all.get(i).item.getItem(),x->new ArrayList<>()).add(i);
            for(var d:g.active)if(d.is("provider") && (tab!=PATTERNS || d==selectedProvider))for(int k=0;k<d.recipes.size();k++){
                String id=d.recipes.get(k);
                var out=product(g,id);
                if(out.isEmpty())continue;
                boolean found=false;
                if(tab==STOCK)for(int j:byType.getOrDefault(out.getItem(),List.of())){
                    Row row=all.get(j);
                    if(same(row.item,out)){
                        if(row.id.isEmpty())all.set(j,new Row(row.item,row.n,id,row.device,row.slot,row.disk,row.entry));
                        found=true;
                    }
                }
                if(!found){
                    if(tab==STOCK)byType.computeIfAbsent(out.getItem(),x->new ArrayList<>()).add(all.size());
                    all.add(new Row(out.copyWithCount(1),tab==STOCK?0:out.getCount(),id,d,k,null,null));
                }
            }
        }
        if(tab==QUEUE)for(var d:g.active)if(d.compute() && !d.recipes.isEmpty()){
            String id=d.recipes.getFirst();var out=product(g,id);
            all.add(new Row(out.isEmpty()?new ItemStack(Items.BARRIER):out,d.recipes.size(),id,d,0,null,null));
        }
        if(tab==RECOVERY)for(var e:g.store.retained(host.owner))if(!e.sample.isEmpty())
            all.add(new Row(e.sample,e.count,"",null,0,null,e));
        if(tab==STOCK && stockFilter!=0)all.removeIf(r->stockFilter==1?r.n==0:r.id.isEmpty());
        boolean sortable=tab==STOCK || tab==BENCH || tab==PATTERNS;
        if((tab==STOCK || tab==BENCH) && origin!=0)
            all.removeIf(r->origin==1?r.disk==null:r.disk!=null || r.n==0);
        if(sortable && sort==1)all.sort(Comparator.comparing(r->r.item.getHoverName().getString(),String.CASE_INSENSITIVE_ORDER));
        if(sortable && sort==2)all.sort(Comparator.comparingLong(Row::n).reversed());
        if(sortable && sort==3)all.sort(Comparator.comparing(r->BuiltInRegistries.ITEM.getKey(r.item.getItem()).toString()));
        if(sortable && reverse)Collections.reverse(all);
        if(pin && tab==STOCK && !g.controller.orders.isEmpty()){
            var recent=product(g,g.controller.orders.getFirst());
            all.sort(Comparator.comparing(r->!same(r.item,recent)));
        }
        if(tab!=PATTERNS && !query.isBlank())all.removeIf(r->!(r.item.getHoverName().getString()+" "+BuiltInRegistries.ITEM.getKey(r.item.getItem())+" "+r.id).toLowerCase(Locale.ROOT).contains(query));
        return all;
    }
    private ItemStack machine(Grid g,Device provider){
        var pos=provider.getBlockPos();
        var icon=provider.getBlockState().getBlock().asItem().getDefaultInstance();
        for(var face:net.minecraft.core.Direction.values()){
            var p=pos.relative(face);
            if(!provider.serves(p)||!g.level.hasChunkAt(p))continue;
            if(g.level.getBlockEntity(p) instanceof Device d?!d.is("fabricator")&&!ThermalProcess.processor(d.kind):
                g.level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,p,face.getOpposite())==null)continue;
            var machine=g.level.getBlockState(p).getBlock().asItem().getDefaultInstance();
            if(!machine.isEmpty()){icon=machine;break;}
        }
        icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,icon.getHoverName().copy().append(" · "+provider.recipes.size()+"/"+provider.patternLimit()+" · "+pos.toShortString()));
        return icon;
    }
    private void refresh(Grid g){
        lastRefresh=user.level().getGameTime();
        if(tab==ANALYZER){
            state.set(TAB,ANALYZER);state.set(1,g.used);state.set(2,host.is("data_switch")?512:host.cable());
            state.set(3,g.capacity);state.set(12,host.is("server_rack")?host.temperature:0);
            state.set(13,host.is("server_rack")?ServerRack.capacity(host):0);
            state.set(14,host.is("server_rack")?ServerRack.draw(host):0);
            state.set(4,g.loads.getOrDefault(host,0));state.set(5,g.nodes.size());
            state.set(6,g.controller==null?0:g.online(g.controller)?2:1);state.set(7,host.smart?1:0);
            state.set(15,host.is("server_rack")?ServerRack.state(host):host.is("data_switch")?8:0);
            int energy=host.is("server_rack")?host.power.getEnergyStored():g.controller==null?0:g.controller.power.getEnergyStored();
            state.set(8,energy&65535);state.set(9,energy>>>16);
            state.set(10,host.channels());state.set(11,g.active.contains(host)?1:0);
            return;
        }
        if(tab==GENERATOR){
            state.set(TAB,GENERATOR);
            var route=host.energy.find(false);
            int stored=route==null?0:route.target().power.getEnergyStored();
            state.set(1,host.fuel&65535);state.set(2,host.fuel>>>16);
            state.set(4,stored&65535);state.set(5,stored>>>16);
            state.set(6,route==null?0:route.limit());
            state.set(7,host.energy.tick>=lastRefresh-1?host.energy.used:0);
            state.set(8,route!=null || g.controller!=null?1:0);
            state.set(9,route!=null && route.target().is("server_rack")?1:0);
            return;
        }
        boolean online=g.online(host);
        if(lastRefresh-lastAction>65)notice="";
        if(tab==BUS){
            state.set(TAB,BUS);state.set(CHANNELS,online?g.used:-1);
            state.set(MODE,host.kinds[0]);state.set(SELECT,host.is("importer")?1:0);
            int cap=host.capacity(),cols=cap==9?3:9,visible=Math.min(lines,cap/cols);
            state.set(HEIGHT,visible);state.set(12,cap);state.set(13,cols);
            page=Math.clamp(page,0,cap/cols-visible);state.set(PAGE,page);state.set(PAGES,1+cap/cols-visible);
            display.clearContent();
            for(int k=0;k<visible*cols;k++){
                int slot=page*cols+k;display.setItem(k<27?k:k+13,host.filters[slot].copy());state.set(16+k,host.kinds[slot]);
            }
            for(int n=0;n<4;n++)display.setItem(27+n,host.upgrades[n].copy());
            state.set(15,host.requireSignal?1:0);state.set(14,host.itemRate());label(37,notice.isEmpty()&&FaceEnergy.rate(host)>0?
                (FaceEnergy.output(host)?"Saída ":"Entrada ")+FaceEnergy.rate(host)+" FE/t":notice);return;
        }
        var nextPorts=online && (tab==TANKS || tab==STOCK)?Reservoir.ports(g,tab==TANKS?query:""):List.<Reservoir.Port>of();
        if(!ports.equals(nextPorts)){ports=nextPorts;state.set(REV,(val(REV)+1)&32767);}
        var groups=online && tab==PATTERNS?g.active.stream()
            .filter(d->d.is("provider"))
            .sorted(Comparator.comparing(Device::getBlockPos))
            .filter(d->query.isBlank() || machine(g,d).getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)
                || d.recipes.stream().anyMatch(id->(id+" "+product(g,id).getHoverName().getString()).toLowerCase(Locale.ROOT).contains(query)))
            .toList():List.<Device>of();
        if(selectedProvider!=null && !groups.contains(selectedProvider))selectedProvider=null;
        if(!groups.equals(machines)){machines=groups;state.set(REV,(val(REV)+1)&32767);}
        state.set(EXPANDED,selectedProvider==null?0:1);
        state.set(RESOURCES,(ports.stream().anyMatch(p->!p.chemical())?1:0)+(ports.stream().anyMatch(Reservoir.Port::chemical)?2:0));
        var all=online?list(g):List.<Row>of();
        state.set(12,stockFilter);state.set(13,sort);
        state.set(14,Math.min(32767,g.store.pending(host.owner)));
        state.set(HEIGHT,lines);
        int limit=tab==STOCK?15*lines:tab==PATTERNS?9:27;
        boolean grouped=tab==PATTERNS || tab==TANKS;
        int pages=tab==STOCK?Math.max(1,(all.size()+14)/15-lines+1):tab==TANKS?Math.max(1,(ports.size()+2)/3):grouped && selectedProvider==null?Math.max(1,(machines.size()+2)/3):Math.max(1,(all.size()+limit-1)/limit);
        page=Math.min(page,pages-1);
        int first=grouped&&selectedProvider==null?0:(tab==STOCK?15:limit)*page;
        var next=List.copyOf(all.subList(first,Math.min(all.size(),first+limit)));
        boolean changed=rows.size()!=next.size();
        for(int i=0;!changed && i<rows.size();i++){
            Row a=rows.get(i),b=next.get(i);
            changed=!same(a.item,b.item)||a.n!=b.n||!a.id.equals(b.id)||a.device!=b.device||a.slot!=b.slot||a.disk!=b.disk||a.entry!=b.entry;
        }
        if(changed){
            state.set(REV,(val(REV)+1)&32767);
            if(activeRow>=0 && (activeRow>=next.size() || activeRow>=rows.size() ||
                !same(rows.get(activeRow).item,next.get(activeRow).item) || rows.get(activeRow).device!=next.get(activeRow).device))activeRow=-1;
        }
        rows=next;
        if(tab==QUEUE && activeRow<0 && !rows.isEmpty())activeRow=0;
        display.clearContent();
        if(tab==TANKS){
            for(int i=0;i<3 && page*3+i<ports.size();i++){
                var port=ports.get(page*3+i);
                display.setItem(90+i,port.display());
                display.setItem(27+i,Reservoir.ssd(port.chemical()).getDefaultInstance());
            }
        }else if(grouped){
            if(selectedProvider!=null)display.setItem(90,machine(g,selectedProvider));
            else for(int i=0;i<3 && page*3+i<machines.size();i++)display.setItem(90+i,machine(g,machines.get(page*3+i)));
        }
        for(int i=0;i<75;i++){
            Row row=i<rows.size()?rows.get(i):null;
            if(row!=null)display.setItem(i<27?i:i<45?i+13:i+15,row.item.copyWithCount(1));
            for(int j=0;j<4;j++)state.set(16+5*i+j,row==null?0:(short)(row.n>>>(16*j)));
            state.set(20+5*i,row!=null && !row.id.isEmpty()?1:0);
        }
        state.set(11,trail.isEmpty()?0:1);state.set(TAB,tab);state.set(PAGE,page);state.set(PAGES,pages);state.set(SELECT,activeRow);
        state.set(CHANNELS,online?g.used:-1);
        state.set(MODE,0);state.set(LINKS,0);state.set(INSTALLED,0);state.set(ALTS,0);state.set(PAUSED,0);
        label(37,online?notice:g.reason(host));label(38,"");label(39,"");
        if(!online)return;
        if(tab==BENCH){
            for(int i=0;i<9;i++)display.setItem(27+i,bench.getItem(i).copy());
            display.setItem(36,benchOutput(g));
        }
        if(tab==PATTERNS){
            if(!detail.isEmpty())preview(g);
            for(int k=0;k<PatternRoute.SIZE;k++)state.set(ROUTE+k,routes.values[k]);
            if(editor!=0){state.set(MODE,editor);state.set(ALTS,variants.size());}
            if(chemical!=null && Reservoir.mek())display.setItem(26,Infusion.icon(chemical,dose));
            if(fluid!=null)display.setItem(93,ProcessFluid.icon(fluid,volume));
            for(int j=0;j<2;j++)display.setItem(94+j,extra[j].copy());
            if(process){state.set(MODE,5);display.setItem(36,expected.copy());}
            if(manualPattern){
                int mask=0;
                for(int k=0;k<9;k++){
                    display.setItem(27+k,ghosts[k].copy());
                    if(!ghosts[k].isEmpty() && !options(g,ghosts[k]).isEmpty())mask|=1<<k;
                }
                state.set(LINKS,mask);
            }
            ItemStack blank=Nexus.ITEMS_REF.get("blank_pattern").get().getDefaultInstance();
            long count=user.getInventory().countItem(blank.getItem());
            for(var disk:g.disks()){var e=disk.find(blank);if(e!=null)count+=e.count;}
            state.set(15,(int)Math.min(32767,count));
            display.setItem(58,host.module.copy());
            if(!detail.isEmpty())display.setItem(59,encoded(g,detail));
        }
        if(activeRow>=0 && activeRow<rows.size()){
            Row row=rows.get(activeRow);
            if(tab==QUEUE)state.set(PAUSED,row.device.paused?1:0);
            if(tab==QUEUE){
                var worker=row.device;
                state.set(12,Math.max(worker.totalSteps,worker.recipes.size()));
                label(38,worker.getBlockPos().toShortString()+" · "+ServerRack.lanes(worker)+(ServerRack.lanes(worker)==1?" via":" vias"));
                String task=worker.paused?"Pausado":worker.furnace==null?"Aguardando execução":
                    worker.recipes.getFirst().startsWith("!")?"Envios "+worker.sent+" · Retornos "+worker.collected:"Na fornalha";
                label(39,task+(worker.furnace==null?"":" · "+worker.furnace.toShortString()));
            }
        }
    }
    private void preview(Grid g){
        var r=Manufacturing.recipe(g,detail);
        if(r==null){detail="";return;}
        if(r instanceof MachinePattern mp && !process){
            System.arraycopy(mp.route.values,0,routes.values,0,PatternRoute.SIZE);
            chemical=mp.chemical;dose=mp.dose;fluid=mp.fluid;volume=mp.volume;
            Arrays.fill(extra,ItemStack.EMPTY);
            for(int j=1;j<mp.outputs.size();j++)extra[j-1]=mp.outputs.get(j).copy();
        }
        int w=r instanceof ShapedRecipe shaped?shaped.getWidth():3;
        if(w<1 || w>3 || Manufacturing.inputs(r).size()>w*3){label(37,"Receita fora da grade 3x3");return;}
        state.set(MODE,r instanceof MachinePattern?5:r instanceof AbstractCookingRecipe?2:r instanceof StonecutterRecipe?3:r instanceof SmithingRecipe?4:1);
        var out=product(g,detail);
        display.setItem(36,out);
        label(38,detail);
        state.set(ALTS,options(g,out).size());
        int mask=0;
        for(int i=0;i<Manufacturing.inputs(r).size();i++){
            var opts=Manufacturing.inputs(r).get(i).getItems();
            if(opts.length==0)continue;
            int k=i/w*3+i%w;
            display.setItem(27+k,r instanceof MachinePattern mp?mp.parts.get(i).copy():opts[0].copyWithCount(1));
            if(!options(g,opts[0]).isEmpty())mask|=1<<k;
        }
        state.set(LINKS,mask);
        for(var d:g.active)if(d.is("provider") && d.recipes.contains(detail)){
            state.set(INSTALLED,1);
            label(39,"Provedor "+d.getBlockPos().toShortString()+" • slot "+(1+d.recipes.indexOf(detail)));
            break;
        }
        if(originalProvider!=null && !detail.equals(originalId) && same(out,product(g,originalId)))state.set(INSTALLED,val(INSTALLED)==1?1:2);
    }
    private ItemStack benchOutput(Grid g){
        var input=bench.asCraftInput();
        var holder=g.level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,g.level).orElse(null);
        result.setItem(0,ItemStack.EMPTY);
        if(holder!=null && result.setRecipeUsed(g.level,user,holder)){
            var out=holder.value().assemble(input,g.level.registryAccess());
            if(out.isItemEnabled(g.level.enabledFeatures()))result.setItem(0,out);
        }
        return result.getItem(0).copy();
    }
    private ItemStack extract(Grid g,Row row,int amount){
        if(row.n<=0)return ItemStack.EMPTY;
        if(row.disk!=null){
            if(!g.disks().contains(row.disk) || !row.disk.entries.contains(row.entry) || !same(row.entry.sample,row.item))return ItemStack.EMPTY;
            int n=(int)Math.min(amount,row.entry.count);
            if(n<=0)return ItemStack.EMPTY;
            row.disk.take(row.entry,n);g.store.setDirty();
            return row.item.copyWithCount(n);
        }
        if(row.device!=null && row.device.is("external") && g.online(row.device)){
            var h=g.handler(row.device);
            if(h!=null && row.slot<h.getSlots() && same(h.getStackInSlot(row.slot),row.item))return h.extractItem(row.slot,amount,false);
        }
        return ItemStack.EMPTY;
    }
    private void inspect(Grid g,String id,boolean child){
        if(id.isEmpty() || Manufacturing.recipe(g,id)==null){notice="Sem receita disponível";return;}
        if(child){
            if(trail.size()>=16 || trail.contains(id) || detail.equals(id)){notice="Volte uma etapa";return;}
            trail.push(detail);
        }else if(tab==PATTERNS){
            if(detail.isEmpty())parentPage=page;
            trail.clear();activeRow=-1;
        }else reset(PATTERNS);
        detail=id;
        clearGhosts();originalId=id;originalProvider=null;
        for(var d:g.active)if(d.is("provider") && d.recipes.contains(id)){
            originalProvider=d;originalSlot=d.recipes.indexOf(id);break;
        }
    }
    private void byItem(Grid g,ItemStack sample,boolean child){
        if(sample.isEmpty())return;
        var options=options(g,sample);
        if(options.isEmpty()){notice="Sem receita disponível";return;}
        for(var d:g.active)if(d.is("provider"))for(String id:d.recipes)if(options.contains(id)){inspect(g,id,child);return;}
        inspect(g,options.getFirst(),child);
    }
    private void clearGhosts(){Arrays.fill(routes.values,0);chemical=null;dose=0;fluid=null;volume=0;Arrays.fill(extra,ItemStack.EMPTY);editor=0;variants=List.of();process=false;expected=ItemStack.EMPTY;Arrays.fill(ghosts,ItemStack.EMPTY);manualPattern=false;}
    private ItemStack encoded(Grid g,String id){
        var stack=Nexus.ITEMS_REF.get("encoded_pattern").get().getDefaultInstance();
        var tag=new net.minecraft.nbt.CompoundTag();tag.putString("recipe",id);
        tag.putString("output",BuiltInRegistries.ITEM.getKey(product(g,id).getItem()).toString());
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("Padrão • ").append(product(g,id).getHoverName()));
        return stack;
    }
    private void patternCursor(Grid g,boolean install){
        var hand=getCarried();
        if(hand.isEmpty()){
            if(detail.isEmpty() || !supports(PATTERNS,Manufacturing.recipe(g,detail)))return;
            if(!Manufacturing.consumeBlank(g,user,host)){notice="Falta um padrão em branco";return;}
            setCarried(encoded(g,detail));return;
        }
        if(!hand.is(Nexus.ITEMS_REF.get("encoded_pattern").get()))return;
        var data=hand.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if(data==null)return;
        String id=data.copyTag().getString("recipe");
        if(!supports(PATTERNS,Manufacturing.recipe(g,id)))return;
        inspect(g,id,false);
        if(!install)return;
        if(originalProvider!=null){notice="Padrão já instalado";return;}
        for(var node:g.active)if(node.is("provider") && (selectedProvider==null || node==selectedProvider) && node.recipes.size()<node.patternLimit()){
            node.recipes.add(id);node.setChanged();hand.shrink(1);
            inspect(g,id,false);notice="Padrão instalado";return;
        }
        notice="Provedor sem espaço";
    }
    private void encodeProcess(){
        var compact=new PatternRoute();
        int at=0;
        for(int k=0;k<9;k++)if(!ghosts[k].isEmpty())compact.values[at++]=routes.values[k];
        compact.values[9]=routes.values[9];at=10;
        for(int k=0;k<2;k++)if(!extra[k].isEmpty())compact.values[at++]=routes.values[10+k];
        compact.values[12]=routes.values[12];compact.values[13]=routes.values[13];
        detail=compact.encode(MachinePattern.encode(ghosts,expected,chemical,dose,fluid,volume,extra));
        if(detail.isEmpty() && !expected.isEmpty() && Arrays.stream(ghosts).anyMatch(s->!s.isEmpty()))
            notice="Confira tipos, saídas repetidas e tamanho do padrão";
    }
    private void editProcess(){
        if(!manualPattern)for(int k=0;k<9;k++)ghosts[k]=item(27+k).copy();
        process=true;manualPattern=true;editor=5;expected=item(36).copy();
    }
    private void ghost(Grid g,int mask,String key){
        if(mask<=0 || mask>511)return;
        ItemStack source;
        if(key.equals("-") || key.equals("~"))source=ItemStack.EMPTY;
        else if(key.isEmpty() || key.equals("+")){
            source=getCarried().copy();
            if(source.isEmpty())return;
            source.setCount(process && key.isEmpty()?Math.max(1,source.getCount()/Integer.bitCount(mask)):1);
        }
        else{
            var id=net.minecraft.resources.ResourceLocation.tryParse(key);
            if(id==null || !BuiltInRegistries.ITEM.containsKey(id))return;
            source=BuiltInRegistries.ITEM.get(id).getDefaultInstance();
            if(source.isEmpty() || !source.isItemEnabled(g.level.enabledFeatures()))return;
        }
        if(!manualPattern)for(int k=0;k<9;k++)ghosts[k]=item(27+k).copy();
        manualPattern=true;
        for(int k=0;k<9;k++)if((mask&(1<<k))!=0){
            if(process && key.equals("~") && ghosts[k].getCount()>1)ghosts[k].shrink(1);
            else if(process && key.equals("+") && same(ghosts[k],source)){
                ghosts[k].setCount(Math.min(source.getMaxStackSize(),ghosts[k].getCount()+1));
            }else ghosts[k]=source.copy();
        }
        if(process){encodeProcess();return;}
        if(editor==3 || editor==4){
            var rm=g.level.getRecipeManager();
            if(editor==3){
                var single=new SingleRecipeInput(ghosts[0]);
                variants=ghosts[0].isEmpty()?List.of():rm.getAllRecipesFor(RecipeType.STONECUTTING).stream()
                    .filter(h->h.value().matches(single,g.level)).map(h->h.id().toString()).sorted().toList();
            }else{
                var smith=new SmithingRecipeInput(ghosts[0],ghosts[1],ghosts[2]);
                variants=rm.getAllRecipesFor(RecipeType.SMITHING).stream().filter(h->h.value() instanceof SmithingTransformRecipe && h.value().matches(smith,g.level))
                    .map(h->h.id().toString()).sorted().toList();
            }
            detail=variants.isEmpty()?"":variants.getFirst();return;
        }
        var input=CraftingInput.ofPositioned(3,3,Arrays.asList(ghosts)).input();
        var match=g.level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,g.level).orElse(null);
        detail=match==null || !supports(PATTERNS,match.value())?"":match.id().toString();
    }
    private void replace(Grid g){
        if(originalProvider==null || !g.online(originalProvider) || originalSlot>=originalProvider.recipes.size()
            || !originalProvider.recipes.get(originalSlot).equals(originalId) || product(g,detail).isEmpty()
            || !same(product(g,originalId),product(g,detail))){notice="O padrão mudou. Reabra o slot";return;}
        for(var d:g.active){
            if(d.compute() && d.recipes.contains(originalId)){notice="Padrão em uso";return;}
            if(d.is("provider") && d.recipes.contains(detail)){notice="Receita já instalada";return;}
        }
        originalProvider.recipes.set(originalSlot,detail);originalProvider.setChanged();originalId=detail;notice="Padrão atualizado no mesmo slot";
    }
    static boolean supports(int view,Recipe<?> r){
        if(view==PATTERNS && Reservoir.mek() && Infusion.supports(r))return true;
        if(r==null || r.isSpecial() || Manufacturing.inputs(r).isEmpty() || !r.canCraftInDimensions(3,3))return false;
        return (view==PATTERNS && Manufacturing.supported(r)) ||
               ((view==PATTERNS || view==BENCH) && r instanceof CraftingRecipe && Manufacturing.inputs(r).size()<=9);
    }
    private record Material(ItemStack stack,Storage.Disk disk,Storage.Entry entry){}
    private void transfer(Grid g,String id){
        if(tab==PATTERNS && Reservoir.mek() && !id.startsWith("!")){
            var key=net.minecraft.resources.ResourceLocation.tryParse(id);
            var holder=key==null?null:g.level.getRecipeManager().byKey(key).orElse(null);
            if(holder!=null && Infusion.supports(holder.value())){
                id=Infusion.pattern(g,holder.value());
                if(id.isEmpty()){notice="Receita química incompatível";return;}
            }
        }
        Recipe<?> recipe=Manufacturing.recipe(g,id);
        if(!supports(tab,recipe) || product(g,id).isEmpty()){notice="Receita incompatível";return;}
        if(tab==PATTERNS){
            clearGhosts();
            if(!detail.isEmpty() && same(product(g,detail),product(g,id)))detail=id;
            else inspect(g,id,false);
            return;
        }
        if(!bench.isEmpty()){notice="Esvazie a grade primeiro";return;}
        int width=recipe instanceof ShapedRecipe shaped?shaped.getWidth():3;
        if(width<1 || width>3 || recipe.getIngredients().size()>3*width)return;
        var pool=new ArrayList<Material>();
        for(ItemStack stack:user.getInventory().items)if(!stack.isEmpty())pool.add(new Material(stack,null,null));
        for(var disk:g.disks())for(var entry:disk.entries)if(!entry.sample.isEmpty())pool.add(new Material(entry.sample,disk,entry));
        Material[] plan=new Material[9];
        var reserved=new IdentityHashMap<Material,Integer>();
        var positions=new ArrayList<Integer>();
        for(int i=0;i<recipe.getIngredients().size();i++)if(!recipe.getIngredients().get(i).isEmpty())positions.add(i);
        positions.sort(Comparator.comparingInt(i->recipe.getIngredients().get(i).getItems().length));
        for(int i:positions){
            var ingredient=recipe.getIngredients().get(i);
            int pos=i/width*3+i%width;
            for(var m:pool){
                long available=m.disk==null?m.stack.getCount():m.entry.count;
                if(available>reserved.getOrDefault(m,0) && ingredient.test(m.stack)){
                    reserved.merge(m,1,Integer::sum);plan[pos]=m;break;
                }
            }
            if(plan[pos]==null){notice="Faltam ingredientes no inventário ou SSD";return;}
        }
        var stacks=Arrays.stream(plan).map(m->m==null?ItemStack.EMPTY:m.stack.copyWithCount(1)).toList();
        var input=CraftingInput.ofPositioned(3,3,stacks).input();
        var match=g.level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,g.level).orElse(null);
        if(match==null || !match.id().toString().equals(id)){notice="Grade incompatível com a receita";return;}
        for(int k=0;k<9;k++){
            var m=plan[k];if(m==null)continue;
            if(m.disk==null)m.stack.shrink(1);
            else{m.disk.take(m.entry,1);g.store.setDirty();}
            bench.setItem(k,stacks.get(k));
        }
        user.getInventory().setChanged();
    }
    private void order(Grid g,String id,String expression){
        var product=product(g,id);
        if(product.isEmpty())return;
        var resource=ProcessResource.of(product);
        long stored=resource==null?0:Math.min(Integer.MAX_VALUE,resource.available(g));
        if(resource==null)for(var disk:g.disks()){
            var e=disk.find(product);
            if(e!=null)stored=Math.min(Integer.MAX_VALUE,stored+e.count);
        }
        int n=RequestAmount.extra(expression,(int)stored);
        if(n<=0){notice=n==0?"Meta já atingida":"Quantidade inválida";return;}
        int batches=(n-1)/(resource==null?product.getCount():resource.amount())+1;
        if(batches>64){notice="Limite de 64 execuções por pedido";return;}
        notice=Manufacturing.order(g,id,batches,notifyDone);
        if(notice.startsWith("Pedido aceito"))reset(QUEUE);
    }
    private void blankSlot(ItemStack stack,boolean right){
        var blank=Guide.item("blank_pattern");
        if(!host.module.isEmpty() && !host.module.is(blank))return;
        if(stack.isEmpty()){
            if(!host.module.is(blank))return;
            setCarried(host.module.split(right?(host.module.getCount()+1)/2:host.module.getCount()));
        }else if(stack.is(blank) && (host.module.isEmpty() || same(stack,host.module))){
            int n=Math.min(stack.getMaxStackSize()-host.module.getCount(),right?1:stack.getCount());
            if(n<=0)return;
            if(host.module.isEmpty())host.module=stack.split(n);
            else{host.module.grow(n);stack.shrink(n);}
        }else return;
        host.setChanged();user.getInventory().setChanged();
    }
    private void fuel(ItemStack stack,boolean one){
        if(!stack.is(Items.COAL) && !stack.is(Items.CHARCOAL))return;
        int n=Math.min((1000000-host.fuel)/10000,one?1:stack.getCount());
        if(n<=0)return;
        host.fuel+=n*10000;stack.shrink(n);host.setChanged();
        user.getInventory().setChanged();refresh(Grid.scan(host));sendAllDataToRemote();
    }
    void act(TerminalAction command){
        if(user==null || !stillValid(user) || command.menu()!=containerId)return;
        long now=user.level().getGameTime();
        if(now!=lastAction){lastAction=now;burst=0;}
        if(++burst>12 || tab==ANALYZER)return;
        var g=Grid.scan(host);
        if(tab==GENERATOR){
            if(command.op().equals("fuel"))fuel(getCarried(),command.index()==1);
            return;
        }
        if(tab==BUS){
            if(!ResourceBus.isBus(host))return;
            if(command.op().equals("prefs") || command.op().equals("scroll")){
                if(command.op().equals("prefs"))lines=2+((command.index()>>10)&3);
                else page=command.index();
                refresh(g);broadcastChanges();return;
            }
            if(command.op().equals("redstone")){
                host.requireSignal=!host.requireSignal;host.setChanged();
                notice=host.requireSignal?"Exige sinal de redstone":"Sempre ativo";
                refresh(g);broadcastChanges();return;
            }
            if(command.op().equals("card")){
                boolean changed=host.card(command.index(),getCarried(),user);
                notice=changed?"":"Verifique vagas e filtros";
                refresh(g);sendAllDataToRemote();return;
            }
            if(!command.op().equals("bus"))return;
            int slot=command.index()/4,kind=command.index()%4;
            if(command.index()<0 || slot>=host.capacity() || kind>2)return;
            boolean ok=command.value().isEmpty()?ResourceBus.sample(host,slot,getCarried(),kind==1)
                :ResourceBus.ghost(host,slot,kind,command.value());
            notice=ok?"":"Use uma amostra de fluido ou químico";
            if(ok && host.kinds[slot]>0 && host.upgrades[3+host.kinds[slot]].isEmpty())
                notice=host.kinds[slot]==1?"Instale o cartão de fluidos":"Instale o cartão de químicos";
            refresh(g);broadcastChanges();return;
        }
        if(!g.online(host)){user.closeContainer();return;}
        String op=command.op(),text=command.value();
        int i=command.index();
        if(op.equals("freeze")){
            frozen=tab==STOCK && i==1;
            if(!frozen)refresh(g);
            return;
        }
        if(command.revision()!=val(REV) && !op.equals("tab") && !op.equals("search") && !op.equals("prefs") && !op.equals("scroll")){
            notice="A lista mudou. Tente novamente";refresh(g);broadcastChanges();return;
        }
        Row row=i>=0 && i<rows.size()?rows.get(i):null;
        ItemStack inv=i>=0 && i<36?item(40+i):ItemStack.EMPTY;
        notice="";
        switch(op){
            case "route"->{
                if(tab!=PATTERNS||val(MODE)!=5||i<0||i>=PatternRoute.SIZE)break;
                int value=routes.values[i];
                int face=value&7,slot=value>>3;
                switch(text){
                    case "next"->face=(face+1)%7;
                    case "prev"->face=(face+6)%7;
                    case "+"->{if(i<12)slot=Math.min(255,slot+1);}
                    case "-"->slot=Math.max(0,slot-1);
                    case "reset"->{face=0;slot=0;}
                    default->{return;}
                }
                editProcess();routes.values[i]=slot*8+face;encodeProcess();
            }
            case "medium"->{
                if(tab!=PATTERNS||val(MODE)!=5||i<0||i>=12)break;
                ItemStack icon;
                if(text.equals("sample")){
                    var held=getCarried();
                    var key=ProcessFluid.sample(held);
                    if(key!=null)icon=ProcessFluid.icon(key,1000);
                    else if(Reservoir.mek() && Infusion.sample(held)!=null)icon=Infusion.icon(Infusion.sample(held),1);
                    else{notice="Use um balde ou tanque preenchido";break;}
                }else{
                    var current=ProcessResource.of(item(i<9?27+i:i==9?36:130+i));
                    if(current==null)break;
                    int amount;
                    try{amount=Integer.parseInt(text);}catch(NumberFormatException e){break;}
                    if(amount<1||amount>Reservoir.LIMIT)break;
                    icon=current.gas()?Infusion.icon(current.key(),amount):ProcessFluid.icon(current.key(),amount);
                }
                editProcess();
                if(i<9)ghosts[i]=icon;else if(i==9)expected=icon;else extra[i-10]=icon;
                encodeProcess();
            }
            case "process"->{
                if(tab!=PATTERNS)break;
                if(i!=0 && i!=3 && i!=4 && i!=5)break;
                int next=i;
                clearGhosts();detail="";trail.clear();originalProvider=null;
                editor=next;process=editor==5;manualPattern=editor!=0;
            }
            case "fluid"->{
                if(tab!=PATTERNS || val(MODE)!=5 || i<0 || i>Reservoir.LIMIT)break;
                var selected=i==0?null:text.isEmpty()?ProcessFluid.sample(getCarried()):
                    text.equals("=")?fluid:net.minecraft.resources.ResourceLocation.tryParse(text);
                if(i>0 && !ProcessFluid.valid(selected)){notice="Selecione um fluido compatível";break;}
                editProcess();fluid=selected;volume=i;encodeProcess();
            }
            case "output"->{
                if(tab!=PATTERNS || val(MODE)!=5 || i<0 || i>2)break;
                ItemStack stack=getCarried().copy();
                if(text.equals("-"))stack=ItemStack.EMPTY;
                else if(!text.isEmpty()){
                    var key=net.minecraft.resources.ResourceLocation.tryParse(text);
                    if(key==null || !BuiltInRegistries.ITEM.containsKey(key))break;
                    stack=BuiltInRegistries.ITEM.get(key).getDefaultInstance();
                }
                editProcess();
                if(i==0)expected=stack;else extra[i-1]=stack;
                encodeProcess();
            }
            case "dose"->{
                if(tab!=PATTERNS || val(MODE)!=5 || !Reservoir.mek() || i<0 || i>Reservoir.LIMIT)break;
                var selected=i==0?null:text.isEmpty()?Infusion.sample(getCarried()):
                    text.equals("=")?chemical:net.minecraft.resources.ResourceLocation.tryParse(text);
                if(i>0 && !Infusion.valid(selected)){notice="Selecione um químico compatível";break;}
                if(!manualPattern)for(int k=0;k<9;k++)ghosts[k]=item(27+k).copy();
                process=true;manualPattern=true;editor=5;expected=item(36).copy();
                chemical=selected;dose=i;encodeProcess();
            }
            case "expect"->{
                if(tab!=PATTERNS || val(MODE)!=5)break;
                if(!manualPattern)for(int k=0;k<9;k++)ghosts[k]=item(27+k).copy();
                process=true;manualPattern=true;
                expected=i==1?ItemStack.EMPTY:getCarried().copy();
                encodeProcess();
            }
            case "ghost"->{if(tab==PATTERNS){
                if(val(MODE)==3 || val(MODE)==4)editor=val(MODE);
                if(editor==3)i&=1;
                if(editor==4)i&=7;
                if(val(MODE)==5 && !process){process=true;expected=item(36).copy();}
                ghost(g,i,text);
            }}
            case "erase"->{if(tab==PATTERNS){clearGhosts();detail="";trail.clear();originalProvider=null;}}
            case "paper"->{if(tab==PATTERNS)patternCursor(g,false);}
            case "install"->{if(tab==PATTERNS && !getCarried().isEmpty())patternCursor(g,true);}
            case "transfer"->{if(i==tab)transfer(g,text);}
            case "tab"->{if(i>=0 && i<=TANKS && i!=GENERATOR)reset(i);}
            case "group"->{
                if(tab!=PATTERNS || i<0 || i>=3)break;
                if(selectedProvider!=null){page=Math.max(0,machines.indexOf(selectedProvider)/3);selectedProvider=null;}
                else if(page*3+i<machines.size()){selectedProvider=machines.get(page*3+i);page=0;}
            }
            case "tank"->{
                if(tab==TANKS && i>=0 && i<6 && page*3+i/2<ports.size()){
                    var port=ports.get(page*3+i/2);
                    if(g.active.contains(port.drive()) && port.valid()){
                        var changed=Reservoir.exchange(port,getCarried(),i%2==1);
                        if(changed.isEmpty())notice="Use um único recipiente compatível";
                        else setCarried(changed);
                    }
                }
            }
            case "prefs"->{
                sort=i&3;stockFilter=((i>>2)&3)%3;origin=((i>>4)&3)%3;reverse=(i&64)!=0;
                pin=(i&128)!=0;notifyDone=(i&256)!=0;returnNetwork=(i&512)!=0;
                lines=2+((i>>10)&3);page=0;activeRow=-1;
            }
            case "store"->{if(tab==BENCH)storeBench(g);}
            case "scroll"->{if(tab==STOCK)page=Math.clamp(i,0,val(PAGES)-1);}
            case "page"->{page=Math.clamp(page+Integer.signum(i),0,val(PAGES)-1);activeRow=-1;}
            case "search"->{if(text.length()>48)break;query=text.strip().toLowerCase(Locale.ROOT);page=0;activeRow=-1;}
            case "take","half","quick"->{
                if((tab!=STOCK && tab!=BENCH) || row==null || !getCarried().isEmpty())break;
                int n=(int)Math.min(row.item.getMaxStackSize(),row.n);
                if(op.equals("quick") && user.getInventory().getFreeSlot()<0){notice="Inventário cheio";break;}
                var taken=extract(g,row,op.equals("half")?(n+1)/2:n);
                if(op.equals("quick"))user.getInventory().placeItemBackInInventory(taken);
                else setCarried(taken);
            }
            case "put","putOne"->{
                if((tab!=STOCK && tab!=BENCH) || getCarried().isEmpty())break;
                var stack=getCarried();
                int n=g.deposit(op.equals("putOne")?stack.copyWithCount(1):stack);
                stack.shrink(n);if(n==0)notice="Sem espaço na rede";
            }
            case "restore"->{if(tab==RECOVERY && row!=null && g.store.retained(user.getUUID()).contains(row.entry))
                notice="Recuperados "+g.store.recover(host.owner,row.entry,g)+" itens";}
            case "inventory"->{if(tab==PATTERNS){
                if(inv.is(Guide.item("blank_pattern")))blankSlot(inv,false);
                else byItem(g,inv,false);
            }}
            case "blank"->{if(tab==PATTERNS)blankSlot(getCarried(),i==1);}
            case "inspect"->{if(row!=null){
                if(row.id.isEmpty())byItem(g,row.item,false);else inspect(g,row.id,false);
            }}
            case "child"->{if(tab==PATTERNS && i>=0 && i<9 && !detail.isEmpty())byItem(g,item(27+i),true);}
            case "back"->{if(tab==PATTERNS){
                clearGhosts();
                if(trail.isEmpty()){detail="";originalProvider=null;page=parentPage;}
                else{String prev=trail.pop();var rest=new ArrayDeque<>(trail);inspect(g,prev,false);trail.addAll(rest);}
            }}
            case "variant"->{if(tab==PATTERNS && !detail.isEmpty()){
                if(!variants.isEmpty()){detail=variants.get((variants.indexOf(detail)+1)%variants.size());break;}
                clearGhosts();
                var options=options(g,product(g,detail));
                if(!options.isEmpty())detail=options.get((options.indexOf(detail)+1)%options.size());
            }}
            case "save"->{if(tab==PATTERNS && !detail.isEmpty()){
                notice=Manufacturing.teach(g,user,detail,selectedProvider,host);
                if(notice.startsWith("Gravado"))for(var node:g.active)if(node.is("provider") && node.recipes.contains(detail)){
                    originalProvider=node;originalSlot=node.recipes.indexOf(detail);originalId=detail;break;
                }
            }}
            case "replace"->{if(tab==PATTERNS && val(INSTALLED)==2)replace(g);}
            case "order"->{if((tab==STOCK) && row!=null && !row.id.isEmpty())order(g,row.id,text);}
            case "select"->{if(row!=null)activeRow=i;}
            case "pause","cancel"->{
                if(tab!=QUEUE || row==null || !g.online(row.device) || row.device.recipes.isEmpty()
                    || !row.id.equals(row.device.recipes.getFirst()))break;
                if(op.equals("pause"))row.device.paused=!row.device.paused;
                else{
                    notice=Manufacturing.cancel(row.device);activeRow=-1;
                }
                row.device.setChanged();
            }
            case "clear"->{if(tab==BENCH)for(int k=0;k<9;k++)if(i==-1 || i==k){
                var s=bench.removeItemNoUpdate(k);if(!s.isEmpty())user.getInventory().placeItemBackInInventory(s);
            }}
        }
        state.set(REV,(val(REV)+1)&32767);
        refresh(g);broadcastChanges();
    }
}
