package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.RecipeType;

final class Panel extends ChestMenu {
    private final Device host;
    private final ServerPlayer user;
    private final boolean front,storageView;
    private int first=-1,second=-1,page;
    private UUID dismantling;
    private Storage.Preview preview;
    private final List<Runnable> actions=new ArrayList<>();
    private final List<String> choices=new ArrayList<>();
    private record Source(Storage.Disk disk, Storage.Entry entry, Device external, int slot, ItemStack sample){}
    private final List<Source> rows=new ArrayList<>();
    private ItemStack teaching=ItemStack.EMPTY;
    private boolean recovery;
    private int batch=1;
    private final ItemStack[] displayedBays=new ItemStack[8];

    Panel(int id,Inventory inv,Device host,boolean patternView){
        this(id,inv,host,patternView,true);
    }
    Panel(int id,Inventory inv,Device host,boolean patternView,boolean front){
        super(MenuType.GENERIC_9x6,id,inv,new SimpleContainer(54),6);
        this.host=host;this.patternView=patternView;
        this.front=front;storageView=front&&host.drive();
        this.user=(ServerPlayer)inv.player;
        render();
    }
    private Storage data(){return Storage.get(host.server());}
    private void say(String s){Device.tell(user,s);}
    private static ItemStack icon(ItemStack stack,String label,String... notes){
        ItemStack view=stack.copyWithCount(1);
        view.set(DataComponents.CUSTOM_NAME,Component.literal(label));
        List<Component> lines=new ArrayList<>();
        for(String note:notes)lines.add(Component.literal(note));
        view.set(DataComponents.LORE,new ItemLore(lines));
        return view;
    }
    private void show(int slot,ItemStack item){getContainer().setItem(slot,item);}
    private void button(int slot,Item item,String name,Runnable action){
        show(slot,icon(item.getDefaultInstance(),name));actions.set(slot,action);
    }
    private void clear(){first=second=-1;preview=null;dismantling=null;}
    private void render(){
        getContainer().clearContent();
        actions.clear();
        for(int i=0;i<54;i++)actions.add(()->{});
        if(storageView) { drive();return; }
        if(!patternView){diagnostics();return;}
        var g=Grid.scan(host);
        if(!g.online(host)){say(g.reason(host));return;}
        if(recovery){
            var pending=data().retained(user.getUUID());
            page=Math.min(page,Math.max(0,(pending.size()-1)/45));
            for(int i=0;i<45 && page*45+i<pending.size();i++){
                var e=pending.get(page*45+i);
                if(e.sample.isEmpty()){
                    show(i,icon(Items.BARRIER.getDefaultInstance(),"Registro em quarentena"));
                    continue;
                }
                show(i,icon(e.sample,e.sample.getHoverName().getString()+" × "+e.count,"Clique para devolver à rede"));
                actions.set(i,()->say("Devolvidos "+data().recover(host.owner,e,Grid.scan(host))+" itens à rede"));
            }
            nav(pending.size());
            button(51,Items.CHEST,"Estoque",()->{recovery=false;page=0;});
        } else if(patternView)patterns(g);else stock(g);
    }
    private void drive(){
        if(first>=0 && (displayedBays[first]!=host.bays[first]
                || (second>=0 && displayedBays[second]!=host.bays[second])))clear();
        for(int i=0;i<8;i++){
            var disk=data().mounted(host,i);
            displayedBays[i]=host.bays[i];
            String name="Baia "+(i+1);
            if(Reservoir.specialized(host.bays[i])){
                var s=host.bays[i];
                var port=new Reservoir.Port(host,i,s.is(Reservoir.ssd(true)),s);
                show(i,icon(s,name+" · "+s.getHoverName().getString(),port.contents(),
                    "Reservatório especializado · sem transferência de itens",
                    "Shift + clique para ejetar"));
                continue;
            }
            if(disk==null){
                boolean empty=host.bays[i].isEmpty();
                show(i,icon((empty?Items.GRAY_STAINED_GLASS_PANE:Items.BARRIER).getDefaultInstance(),
                    name+(empty?" · vazia":" · SSD indisponível"),
                    empty?"Clique em um SSD no inventário":"Shift + clique para ejetar"));
                continue;
            }
            String role=i==first?" · ORIGEM":i==second?" · DESTINO":"";
            show(i+9,icon((i==first?Items.ORANGE_STAINED_GLASS_PANE:i==second?Items.LIME_STAINED_GLASS_PANE:
                 Items.BLACK_STAINED_GLASS_PANE).getDefaultInstance(),name+role));
            show(i,icon(host.bays[i],name+" · "+Nexus.SIZES[disk.tier].toUpperCase(Locale.ROOT)+role,
                disk.total()+" itens · "+disk.entries.size()+"/"+disk.policy.maxTypes()+" tipos",
                disk.bytes()+" / "+disk.policy.capacity()+" B","Shift + clique para ejetar"));
        }
        show(8,icon(Items.BOOK.getDefaultInstance(),"Baias de SSD",
            "Transferir itens: selecione origem e destino nas baias 1 a 8.",
            "Confira a prévia e confirme. O excedente fica na origem.",
            "Instalar: clique em um SSD no inventário.",
            "Ejetar: Shift + clique na baia."));
        if(host.is("server_rack"))info(49,Items.COMPARATOR,"Diagnóstico do gabinete",
            "Clique com a mão vazia na traseira do controlador ou de uma fonte.");
        if(preview!=null){
            show(22,icon(Items.PAPER.getDefaultInstance(),"Baia "+(first+1)+" → "+(second+1),
                "Mover "+preview.moved()+" itens","Restam "+preview.left()+" na origem"));
            button(30,Items.RED_DYE,"Cancelar",this::clear);
            if(preview.moved()>0)button(32,Items.LIME_DYE,"Confirmar transferência",()->{
                boolean moved=data().confirm(data().mounted(host,first),data().mounted(host,second),preview);
                say(moved?"Transferidos "+preview.moved()+" itens. Restam "+preview.left():"O saldo mudou. Selecione as baias de novo.");
                clear();
            });
            else show(32,icon(Items.BARRIER.getDefaultInstance(),"Nada pode ser movido"));
        }
        if(first>=0)show(45,icon(Items.ARROW.getDefaultInstance(),"Origem · baia "+(first+1)));
        if(second>=0)show(53,icon(Items.ARROW.getDefaultInstance(),"Destino · baia "+(second+1)));
        if(first>=0 && second<0){
            var disk=data().mounted(host,first);
            button(30,Items.RED_DYE,"Cancelar",this::clear);
            button(36,Items.HOPPER,"Prioridade da bandeja · "+host.priority+" · aumentar",()->{host.priority=host.priority==9?-9:host.priority+1;host.setChanged();Grid.invalidate();});
            if(disk!=null)button(38,Items.PAPER,disk.partition==null?"Restringir ao único tipo armazenado":"Remover partição",()->{
                if(data().mounted(host,first)!=disk)return;
                if(disk.partition!=null)disk.partition=null;
                else if(disk.entries.size()==1)disk.partition=disk.entries.getFirst().raw.copy();
                else{say("Guarde somente o tipo desejado neste SSD");return;}
                disk.revision++;data().setDirty();preview=null;
            });
            if(disk!=null && disk.entries.isEmpty()){
                button(40,Items.IRON_PICKAXE,dismantling==null?"Desmontar SSD vazio":"Confirmar · recuperar núcleo e carcaça",()->{
                    if(dismantling==null){dismantling=disk.id;return;}
                    if(user.getInventory().items.stream().filter(ItemStack::isEmpty).count()<2){
                        say("Libere dois espaços no inventário");return;
                    }
                    if(data().dismantle(host,first,dismantling)){
                        for(String part:List.of("case","core_"+Nexus.SIZES[disk.tier]))
                            user.getInventory().placeItemBackInInventory(Nexus.ITEMS_REF.get(part).get().getDefaultInstance());
                        say("Núcleo e carcaça recuperados");
                    }
                    clear();
                });
            }
        }
    }
    private void bay(int i,boolean shift){
        dismantling=null;
        if(displayedBays[i]!=host.bays[i]){clear();return;}
        if(shift){
            if(host.bays[i].isEmpty())return;
            if(user.getInventory().getFreeSlot()<0){say("Libere um espaço no inventário");return;}
            user.getInventory().add(data().eject(host,i));
            clear();return;
        }
        var d=data().mounted(host,i);
        if(d==null)return;
        if(first<0 || second>=0){clear();first=i;return;}
        if(first==i){clear();return;}
        var a=data().mounted(host,first);
        if(a==null || a==d || displayedBays[first]!=host.bays[first]){clear();return;}
        second=i;
        preview=data().preview(a,d);
    }
    private void nav(int total){
        if(page>0)button(45,Items.ARROW,"Anterior",()->page--);
        if((page+1)*45<total)button(53,Items.ARROW,"Próxima",()->page++);
        button(49,Items.CLOCK,"Atualizar · página "+(page+1),()->{});
    }
    private void stock(Grid g){
        rows.clear();
        for(var d:g.disks())for(var entry:d.entries)if(!entry.sample.isEmpty())
            rows.add(new Source(d,entry,null,-1,entry.sample));
        for(var device:g.active)if(device.is("external")){
            var h=g.handler(device);
            if(h!=null)for(int i=0;i<h.getSlots();i++){
                var sample=h.getStackInSlot(i);
                if(!sample.isEmpty())rows.add(new Source(null,null,device,i,sample.copy()));
            }
        }
        page=Math.min(page,Math.max(0,(rows.size()-1)/45));
        for(int i=0;i<45 && page*45+i<rows.size();i++){
            var r=rows.get(page*45+i);
            var n=r.entry==null?r.sample.getCount():r.entry.count;
            show(i,icon(r.sample,r.sample.getHoverName().getString()+" × "+n,
                r.disk==null?"Externo":"SSD "+Nexus.SIZES[r.disk.tier],"Clique para retirar uma pilha. Direito para uma unidade."));
        }
        nav(rows.size());
        show(47,icon(Items.CHEST.getDefaultInstance(),"Clique em uma pilha do inventário para guardar",g.reason(host)));
        button(51,Items.CRAFTING_TABLE,"Encomendar · padrões",()->host.openPatterns(user));
        button(52,Items.ENDER_CHEST,"Recuperação · "+data().pending(host.owner)+" registros",()->{recovery=true;page=0;});
    }
    private void take(Grid g,int index,int button){
        if(index>=rows.size() || user.getInventory().getFreeSlot()<0){say("Confira a lista e o espaço do inventário");return;}
        Source r=rows.get(index);
        int amount=button==1?1:r.sample.getMaxStackSize();
        ItemStack got;
        if(r.disk!=null){
            if(!g.disks().contains(r.disk) || !r.disk.entries.contains(r.entry))return;
            int n=(int)Math.min(amount,r.entry.count);
            got=r.sample.copyWithCount(n);
            r.disk.take(r.entry,n);
            data().setDirty();
        }else{
            if(!g.online(r.external))return;
            var h=g.handler(r.external);
            if(h==null || h.getSlots()<=r.slot || !ItemStack.isSameItemSameComponents(h.getStackInSlot(r.slot),r.sample))return;
            got=h.extractItem(r.slot,amount,false);
        }
        if(!got.isEmpty())user.getInventory().placeItemBackInInventory(got);
    }
    private void patterns(Grid g){
        choices.clear();
        if(!teaching.isEmpty())choices.addAll(Manufacturing.matches(g,teaching));
        else for(var d:g.active)if(d.is("provider"))for(var id:d.recipes)if(!choices.contains(id))choices.add(id);
        page=Math.min(page,Math.max(0,(choices.size()-1)/45));
        for(int i=0;i<45 && page*45+i<choices.size();i++){
            String id=choices.get(page*45+i);
            var recipe=Manufacturing.recipe(g,id);
            if(recipe==null)continue;
            var output=recipe.getResultItem(g.level.registryAccess());
            if(output.isEmpty())continue;
            var notes=new ArrayList<String>();
            notes.add(id);
            if(recipe.getType()==RecipeType.SMELTING)notes.add("Fornalha · abasteça o combustível");
            for(var ingredient:recipe.getIngredients())if(!ingredient.isEmpty()){
                var options=ingredient.getItems();
                if(options.length>0)notes.add("• "+options[0].getHoverName().getString()+(options.length>1?" ou equivalente":""));
            }
            notes.add(teaching.isEmpty()?"Solicitar "+batch+" execuções":"Gravar por 1 padrão em branco");
            show(i,icon(output,output.getHoverName().getString()+" × "+output.getCount(),notes.toArray(String[]::new)));
            actions.set(i,()->{
                var live=Grid.scan(host);
                if(teaching.isEmpty())say(Manufacturing.order(live,id,batch));
                else{
                    if(!Manufacturing.matches(live,teaching).contains(id)){say("Receita alterada");return;}
                    say(Manufacturing.teach(live,user,id));
                    teaching=ItemStack.EMPTY;
                    page=0;
                }
            });
        }
        nav(choices.size());
        show(47,icon(Items.BOOK.getDefaultInstance(),"Ensinar receita",
            "Clique no produto do inventário. Tenha um padrão vazio.",
            "Depois escolha a receita na lista."));
        if(!teaching.isEmpty()){
            button(46,Items.BARRIER,"Cancelar gravação",()->{ teaching=ItemStack.EMPTY;page=0; });
        }else{
            button(46,Items.REPEATER,"Execuções por pedido · "+batch,()->batch=batch==1?4:batch==4?16:batch==16?64:1);
            for(var d:g.active)if(d.compute()&&!d.recipes.isEmpty()){
                String next=d.recipes.getFirst();
                button(50,Items.RED_DYE,"Cancelar pedido · "+d.recipes.size()+" etapas · "+next,()->{
                    if(Grid.scan(host).online(d) && !d.recipes.isEmpty() && next.equals(d.recipes.getFirst())){
                        say(Manufacturing.cancel(d));
                    }
                });
                break;
            }
        }
        button(48,Items.KNOWLEDGE_BOOK,"Importar do JEI / EMI",()->user.openMenu(
            new net.minecraft.world.SimpleMenuProvider((id,inv,p)->new ViewerMenu(id,inv,host),
                net.minecraft.network.chat.Component.literal("Nexus · Importar padrão"))));
        button(51,Items.CHEST,"Estoque",()->host.open(user,"Nexus · Estoque",false));
    }
    private final boolean patternView;
    private void inventoryClick(int index,Grid g,int button){
        var slot=slots.get(index);
        var item=slot.getItem();
        if(item.isEmpty())return;
        if(storageView){
            if(Nexus.tier(item)<0 && !Reservoir.specialized(item))return;
            for(int i=0;i<8;i++)if(host.bays[i].isEmpty()){
                if(!Reservoir.install(host,i,item) && data().insert(host,i,item)==null)say("Disco ocupado ou sem registro válido");
                slot.setChanged();clear();return;
            }
            say("Drive cheio");
        }else if(patternView){
            if(Manufacturing.matches(g,item).isEmpty()){ say("Sem receita de bancada ou forno");return; }
            teaching=item.copyWithCount(1);
            page=0;
        }else{
            var offered=button==1?item.copyWithCount(1):item;
            int n=g.deposit(offered);
            item.shrink(n);slot.setChanged();
            say(n>0?"Guardados "+n+" itens":"Sem espaço ou disco incompatível");
        }
    }
    private boolean diagnostic(){return !storageView&&!patternView;}
    private long nextRefresh;
    @Override public void broadcastChanges(){
        if(diagnostic() && stillValid(user) && host.server().getGameTime()>=nextRefresh){
            render();nextRefresh=host.server().getGameTime()+10;
        }
        super.broadcastChanges();
    }
    private void info(int slot,Item item,String title,String... lines){
        show(slot,icon(item.getDefaultInstance(),title,lines));
    }
    private void diagnostics(){
        info(4,host.getBlockState().getBlock().asItem(),"Nexus · "+host.getBlockState().getBlock().getName().getString(),"Segure G sobre a máquina no inventário para consultar o manual");
        if(host.is("server_rack")){
            var r=ThermalGrid.read(host,false);
            int cooling=ServerRack.cooling(host);
            boolean formed=Cabinet.formed(host);
            info(10,Items.REDSTONE,ServerRack.stateLabel(ServerRack.state(host)),
                "Carga dos componentes: "+ServerRack.draw(host)+" FE/t",
                "Limite somado das fontes: "+ServerRack.supply(host)+" FE/t",
                "Energia armazenada: "+host.power.getEnergyStored()+" FE",
                "Alimente o gabinete pela tomada FE.");
            info(12,Items.BLAZE_POWDER,host.temperature+" °C",r.heat()+" de calor · +"+r.bonus()+"% por proximidade");
            info(14,Items.WATER_BUCKET,"Central · "+r.mb()+" mB","Chiller local · "+ServerRack.localVolume(host)+" mB",r.state(),r.racks()+" racks · demanda "+r.total()+" / "+r.capacity());
            info(16,Items.SNOWBALL,"Cobertura térmica · "+(r.heat()==0?"—":Math.min(100,100L*cooling/r.heat())+"%"),"Refrigeração disponível · "+cooling);
            info(22,Items.COMPARATOR,ServerRack.capacity(host)+" canais",ServerRack.steps(host)+" etapas máximas",ServerRack.lanes(host)+" vias · "+host.recipes.size()+" etapas restantes");
            int hardware=ServerRack.hardware(host);
            if(hardware==0)info(30,Items.GRAY_STAINED_GLASS_PANE,"Bandeja frontal do controlador",
                host.hasBays()?"SSDs instalados · acesse pela frente":"Instale uma CPU, RAM, GPU ou SSD pela frente");
            else{
                var stack=host.module;
                int slot=28+hardware;
                show(slot,icon(stack,"Bandeja frontal · "+stack.getHoverName().getString(),
                    front?"Clique para retirar. Conclua ou cancele os pedidos antes.":"Retire pela frente com Shift e mão vazia."));
                if(front)actions.set(slot,()->{
                    if(host.module!=stack||ServerRack.hardwareBusy(host)){say("Bandeja indisponível ou pedido em andamento");return;}
                    if(user.getInventory().getFreeSlot()<0){say("Libere um espaço no inventário");return;}
                    host.module=ItemStack.EMPTY;
                    ServerRack.sync(host);user.getInventory().placeItemBackInInventory(stack);
                });
            }
            for(int i=ServerRack.REAR_START;i<ServerRack.NAMES.length;i++){
                var stack=ServerRack.component(host,i);
                String name=ServerRack.NAMES[i],location=switch(i){
                    case 3->formed?"Traseira do controlador":"Traseira do controlador · terço superior";
                    case 4->formed?"Traseira da última fileira · lado LINK":"Traseira do controlador · terço central";
                    default->formed?"Traseira da última fileira · lado FE":"Traseira do controlador · terço inferior";
                };
                if(stack.isEmpty())info(29+i,Items.GRAY_STAINED_GLASS_PANE,name+" · vazio",location,"Clique no encaixe com a peça na mão.");
                else{
                    int tier=ServerRack.tier(host,i);
                    String rating=i==ServerRack.REAR_START?ServerRack.PORT[tier]+" canais por porta DATA":ServerRack.SUPPLY[tier]+" FE/t de capacidade";
                    show(29+i,icon(stack,name+" · "+stack.getHoverName().getString(),rating,location,
                        "Retire no encaixe com Shift e mão vazia."));
                }
            }
            if(front&&!host.recovery.isEmpty())info(40,Items.CHEST,"Peças antigas: "+host.recovery.size(),
                "Recupere no painel traseiro do gabinete.");
            else if(!host.recovery.isEmpty()){
                var part=host.recovery.getFirst();
                show(40,icon(part,"Recuperar "+part.getHoverName().getString(),"Clique para devolver ao inventário.",
                    "Peças antigas: "+host.recovery.size()));
                actions.set(40,()->{
                    if(host.recovery.isEmpty()||host.recovery.getFirst()!=part)return;
                    if(user.getInventory().getFreeSlot()<0){say("Libere um espaço no inventário");return;}
                    host.recovery.removeFirst();host.setChanged();
                    user.getInventory().placeItemBackInInventory(part);
                });
            }
        }else if(host.modularShelf()&&ServerRack.hardware(host)>0){
            show(30,icon(host.module,"Bandeja frontal · "+host.module.getHoverName().getString(),
                "Retire pela frente com Shift e mão vazia.",
                "Conclua ou cancele os pedidos antes de retirar."));
        }else if(host.thermal!=null){
            var t=host.thermal;
            info(10,Items.REDSTONE,host.power.getEnergyStored()+" FE",t.status);
            if(host.is("mixing_tower"))info(16,Items.IRON_BLOCK,t.height()+" andares","Base 3×3 oca · 2 a 6 andares");
            if(host.is("cooling_plant")){
                var r=ThermalGrid.read(host,false);info(16,Items.SNOWBALL,r.state(),r.total()+" / "+r.capacity()+" · "+r.racks()+" racks");
            }
            for(int i=0;i<t.tanks.length;i++){
                var tank=t.tanks[i];
                info(21+i,Items.BUCKET,(tank.isEmpty()?"Vazio":tank.getFluid().getHoverName().getString())+" · "+tank.getFluidAmount()+" / "+tank.getCapacity()+" mB",tank==t.out()?"Saída · colete com balde ou tanque":"Entrada");
            }
            if(t.items!=null)for(int i=0;i<3;i++)show(30+i,t.items.getStackInSlot(i).copy());
        }else{
            var grid=Grid.scan(host);
            info(20,Items.COMPARATOR,grid.reason(host),"Carga local · "+grid.loads.getOrDefault(host,0),"Capacidade da rede · "+grid.capacity);
            info(24,Items.PAPER,host.recipes.size()+(host.is("provider")?" / "+host.patternLimit()+" padrões":" etapas"));
            if(FaceEnergy.rate(host)>0){
                String mode=(FaceEnergy.output(host)?"Saída":"Entrada")+" · "+FaceEnergy.rate(host)+" FE/t";
                if(host.is("external"))button(32,host.upgrades[6].getItem(),mode+" · clique para inverter",()->{
                    host.energyOut=!host.energyOut;host.setChanged();Grid.invalidate();
                });
                else info(32,host.upgrades[6].getItem(),mode,"Limite compartilhado entre as faces");
            }
            if(host.is("external"))for(int i=4;i<=5;i++)show(24+i,host.upgrades[i].copy());
            if(host.is("provider"))button(31,Items.REPEATER,"Bloqueio · "+(host.blocking?"ativo":"inativo"),()->{host.blocking=!host.blocking;host.setChanged();});
        }
        if(host.is("tower_casing")){
            var tower=Chassis.TowerWall.controller(host);
            info(24,Items.IRON_BLOCK,tower==null?"Estrutura incompleta":"Torre · "+tower.thermal.height()+" andares",tower==null?"Confira a base 3×3 e o centro vazio":tower.thermal.status);
        }
        if(host.is("data_switch"))info(24,Items.REPEATER,"DATA · "+Grid.scan(host).loads.getOrDefault(host,0)+" / 512","Entrada na traseira");
        if(host.is("link_hub"))info(24,Items.COMPARATOR,"Servidores · "+Grid.scan(host).nodes.stream().filter(d->d.is("server_rack")).count()+" / 4");
        if(host.is("controller"))info(24,Items.REDSTONE,host.power.getEnergyStored()+" FE","Rede compacta · 16 canais");
        if(host.is("mini_rack"))info(24,Items.COMPARATOR,host.module.isEmpty()?"Sem módulo":host.module.getHoverName().getString(),host.recipes.size()+" etapas");
        if(host.is("heat_sink"))info(24,Items.SNOWBALL,"Dissipação passiva · 96");
        if(host.is("radiator")||host.is("pump")||host.is("coolant_pipe")){
            var t=ThermalGrid.read(host,false);
            if(t!=null)info(24,Items.WATER_BUCKET,t.state(),t.mb()+" mB",t.total()+" / "+t.capacity());
        }
        if(host.is("range_booster")||host.is("dimensional_relay"))info(24,Items.ENDER_PEARL,host.is("range_booster")?"+32 blocos":"Acesso entre dimensões");
        if(host.is("fabricator"))info(24,Items.CRAFTING_TABLE,"Provedores próximos · "+Grid.scan(host).active.stream().filter(d->d.is("provider")&&d.serves(host.getBlockPos())&&d.getBlockPos().distManhattan(host.getBlockPos())==1).count());
        if(Automation.device(host)){
            show(12,host.sample.copy());
            button(22,Items.COMPARATOR,"Meta "+host.threshold+" · dobrar",()->{host.threshold=host.threshold>=65536?1:host.threshold*2;host.setChanged();});
            button(21,Items.REPEATER,"Reduzir pela metade",()->{host.threshold=Math.max(1,host.threshold/2);host.setChanged();});
            if(host.is("stock_interface"))button(30,Items.CRAFTING_TABLE,"Fabricar se faltar · "+host.blocking,()->{host.blocking=!host.blocking;host.setChanged();});
            if(!host.is("level_emitter"))button(32,Items.REDSTONE,"Exigir sinal · "+host.requireSignal,()->{host.requireSignal=!host.requireSignal;host.setChanged();});
        }
        if(host.is("circuit_press")){
            info(20,Items.REDSTONE,host.power.getEnergyStored()+" FE");
            info(22,Guide.item("etched_board"),"Circuito lógico → placa","4.000 FE");
            info(24,Guide.item("resonant_chip"),"Fragmento → chip","16.000 FE");
        }
        var lines=new ArrayList<String>();
        for(var word:Guide.description(host.kind).split(" ")){
            int last=lines.size()-1;
            if(last<0||lines.get(last).length()+word.length()>36)lines.add(word);
            else lines.set(last,lines.get(last)+" "+word);
        }
        info(49,Items.BOOK,"Como usar",lines.toArray(String[]::new));
    }
    @Override public boolean stillValid(Player p){
        return !host.isRemoved() && (front?Cabinet.accessible(host)&&storageView==host.drive():host.is("server_rack"))
            && p==user && host.owner.equals(p.getUUID()) && !p.isSpectator()
            && p.level()==host.getLevel() && p.distanceToSqr(host.getBlockPos().getCenter())<=64;
    }
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public void clicked(int slot,int button,ClickType type,Player player){
        if(!stillValid(player) || slot<0 || slot>=slots.size() ||
                (type!=ClickType.PICKUP && type!=ClickType.QUICK_MOVE))return;
        if(diagnostic()){
            if(slot<54){actions.get(slot).run();render();broadcastChanges();}
            return;
        }
        // Bay operations only need the local drive, even when the network is offline.
        var g=storageView?null:Grid.scan(host);
        if(g!=null && !g.online(host)){say(g.reason(host));user.closeContainer();return;}
        if(slot>=54){if(!recovery)inventoryClick(slot,g,button);}
        else if(storageView && slot<8)bay(slot,type==ClickType.QUICK_MOVE);
        else if(!storageView && !patternView && !recovery && slot<45)take(g,page*45+slot,button);
        else actions.get(slot).run();
        if(user.containerMenu==this){render();sendAllDataToRemote();}
    }
}
