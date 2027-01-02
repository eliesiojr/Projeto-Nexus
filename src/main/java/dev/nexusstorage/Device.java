package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;

final class Device extends BlockEntity {
    final String kind;
    final ThermalProcess thermal;
    java.lang.ref.WeakReference<Grid> cached;
    private void topologyChanged(){
        cached=null;
        if(level instanceof ServerLevel)Grid.invalidate();
    }
    @Override public void setLevel(net.minecraft.world.level.Level world){super.setLevel(world);topologyChanged();}
    @Override public void onLoad(){
        super.onLoad();topologyChanged();
        if(level instanceof ServerLevel l && (getBlockState().getBlock() instanceof Chassis.CabinetPart||is("tower_casing")||is(Pg25Mixer.CASING)||is(Pg25Tower.CASING)))
            l.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    @Override public void setRemoved(){topologyChanged();super.setRemoved();}
    @Override public void clearRemoved(){super.clearRemoved();topologyChanged();}
    @Override public void onChunkUnloaded(){topologyChanged();super.onChunkUnloaded();}

    UUID owner=new UUID(0,0);
    UUID identity=UUID.randomUUID();
    final ItemStack[] bays=new ItemStack[8];
    final ItemStack[] rear;
    final List<ItemStack> recovery;
    ItemStack module=ItemStack.EMPTY;
    final ItemStack[] filters;
    final ItemStack[] upgrades;
    final int[] kinds;
    int nextFilter,delivered;
    final List<String> recipes=new ArrayList<>();
    Direction face=Direction.DOWN;
    final Set<UUID> terminalUsers=new HashSet<>();
    boolean canOpen(UUID id){return owner.equals(id) || is("terminal")&&terminalUsers.contains(id);}
    int fuel,priority;
    int threshold=64;
    boolean requireSignal;
    ItemStack sample=ItemStack.EMPTY;
    final EnergyRoute energy=new EnergyRoute(this);
    boolean smart;
    int localLoad;
    long measured=Long.MIN_VALUE;
    String readout(){
        if(measured<server().getGameTime()-12)return "Cabo inteligente · sem sinal";
        int lit=(8*localLoad+cable()-1)/cable();
        return "§b"+"▮".repeat(lit)+"§8"+"▮".repeat(8-lit)+"§r   "+localLoad+" / "+cable()+" canais";
    }
    int paint=-1;
    int visibleBays;
    long thermalTick=Long.MIN_VALUE;
    ThermalGrid.Reading thermalReading;
    private boolean cabinetDrive(){return modularFront()||is("storage_rack");}
    private int bayMask(){
        int mask=0;
        for(int i=0;i<bays.length;i++)if(!bays[i].isEmpty())mask|=1<<i;
        return mask;
    }
    @Override public void setChanged(){
        super.setChanged();
        if(level instanceof ServerLevel l && cabinetDrive() && !isRemoved()){
            int mask=bayMask();
            if(mask!=visibleBays){
                visibleBays=mask;
                l.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
            }
        }
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider reg){
        var tag=new CompoundTag();
        tag.putInt("paint",paint);
        if(cabinetDrive())tag.putByte("occupied",(byte)bayMask());
        return tag;
    }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public void handleUpdateTag(CompoundTag tag,HolderLookup.Provider reg){
        paint=tag.getInt("paint");
        if(cabinetDrive()){
            visibleBays=tag.getByte("occupied")&255;
            requestModelDataUpdate();
        }
        if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),8);
    }
    @Override public void onDataPacket(net.minecraft.network.Connection net,
            net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet,HolderLookup.Provider reg){
        handleUpdateTag(packet.getTag(),reg);
    }
    // Recent orders live on the controller for the lifetime of this loaded network.
    final Deque<String> orders=new ArrayDeque<>();
    boolean paused,notifyDone;
    BlockPos furnace;
    int totalSteps;
    int sent,fluidSent,partSent,partReceived,collected;
    void resetDispatch(){
        sent=delivered=fluidSent=partSent=partReceived=collected=0;furnace=null;setChanged();
    }
    long activeUntil=-1;
    int nextFab,dispatched,nextMachine;
    boolean blocking,energyOut;
    int patternLimit(){return 9+18*cards("capacity_card");}
    int providerSpeed(){return 1+cards("acceleration_card");}
    long dispatchTick=-1,lastAutomation=Long.MIN_VALUE;
    final EnergyStorage power;
    private EnergyStorage power(int capacity){return new EnergyStorage(capacity,capacity){
        @Override public int receiveEnergy(int n,boolean sim){
            int got=super.receiveEnergy(n,sim);
            if(!sim && got>0)setChanged();
            return got;
        }
        @Override public boolean canExtract(){return false;}
        @Override public int extractEnergy(int n,boolean sim){return 0;}
    };}
    void spend(int n){
        power.deserializeNBT(server().registryAccess(),IntTag.valueOf(power.getEnergyStored()-n));
        setChanged();
    }
    Device(BlockPos p,BlockState s){
        super(Nexus.DEVICE.get(),p,s);
        kind=((DeviceBlock)s.getBlock()).kind;power=power(Pg25Tower.energyCapacity(kind));thermal=ThermalProcess.create(this);
        filters=new ItemStack[ResourceBus.isBus(this)?81:0];kinds=new int[filters.length];
        upgrades=new ItemStack[ResourceBus.isBus(this)||is("external")||is("provider")?7:0];Arrays.fill(upgrades,ItemStack.EMPTY);
        rear=new ItemStack[is("server_rack")?ServerRack.NAMES.length-ServerRack.REAR_START:0];
        recovery=rear.length>0?new ArrayList<>():List.of();
        Arrays.fill(bays,ItemStack.EMPTY);Arrays.fill(rear,ItemStack.EMPTY);Arrays.fill(filters,ItemStack.EMPTY);
    }
    int cards(String name){
        int n=0;
        for(var card:upgrades)if(card.is(Nexus.ITEMS_REF.get(name).get()))n++;
        return n;
    }
    int capacity(){return filters.length==0?0:9+18*cards("capacity_card");}
    int itemRate(){return switch(cards("acceleration_card")){case 1->8;case 2->32;case 3->64;case 4->96;default->1;};}
    int resourceRate(){return 1000<<cards("acceleration_card");}
    boolean card(int i,ItemStack stack,ServerPlayer player){
        if(i<0 || i>=4 || i>=upgrades.length || is("external"))return false;
        var old=upgrades[i];
        if(old.isEmpty()){
            if(!stack.is(Nexus.ITEMS_REF.get("capacity_card").get()) && !stack.is(Nexus.ITEMS_REF.get("acceleration_card").get()))return false;
            upgrades[i]=stack.split(1);
        }else{
            if(!stack.isEmpty() || player.getInventory().getFreeSlot()<0)return false;
            if(old.is(Nexus.ITEMS_REF.get("capacity_card").get()) && is("provider") && recipes.size()>patternLimit()-18)return false;
            if(old.is(Nexus.ITEMS_REF.get("capacity_card").get()) && !is("provider"))
                for(int k=capacity()-18;k<capacity();k++)if(!filters[k].isEmpty())return false;
            player.getInventory().placeItemBackInInventory(old);upgrades[i]=ItemStack.EMPTY;
        }
        nextFilter=0;setChanged();return true;
    }
    ServerLevel server(){return (ServerLevel)Objects.requireNonNull(level);}
    int temperature=25;
    boolean running,tripped;
    boolean modularShelf(){return is("drive")||is("storage_shelf")||is("compute_shelf");}
    boolean modularFront(){return is("server_rack")||modularShelf();}
    boolean hasBays(){return bayMask()!=0;}
    boolean legacyOrder(){return is("compute_shelf")&&!recipes.isEmpty();}
    boolean drive(){return cabinetDrive()&&ServerRack.hardware(this)==0&&!legacyOrder();}
    boolean compute(){return is("server_rack") || is("mini_rack") || legacyOrder();}
    boolean readyForCraft(){return is("server_rack")?running:legacyOrder()&&!hasBays()&&!Reservoir.installed(this) || is("mini_rack") && !module.isEmpty();}
    boolean faceProvider(){return is("provider")&&getBlockState().getBlock() instanceof ScreenPlate;}
    boolean portAllows(Direction side,Device next){
        if(!faceProvider())return true;
        if(next.is("fabricator"))return side==face;
        return side==face.getOpposite();
    }
    boolean serves(BlockPos target){return !faceProvider() || worldPosition.relative(face).equals(target);}
    boolean source(){return is("controller") || is("server_rack");}
    boolean is(String type){return type.equals(kind);}
    int channels(){
        if(cable()>0)return 0;
        return switch(kind){
            case "circuit_press","controller","generator","server_rack","data_switch","link_hub","heat_sink","pump","chiller","radiator","coolant_pipe","demineralizer","cooling_plant","mixing_tower","tower_casing","pg_mixer",Pg25Mixer.ID,Pg25Mixer.CASING,Pg25Mixer.WATER,Pg25Mixer.CONCENTRATE,Pg25Mixer.OUTPUT,Pg25Mixer.ENERGY,Pg25Tower.SMALL,Pg25Tower.MEDIUM,Pg25Tower.LARGE,Pg25Tower.CASING,Pg25Tower.MAKEUP,Pg25Tower.ENERGY,Pg25Tower.DUAL,Pg25Tower.PIPE -> 0;
            case "mini_rack" -> module.isEmpty()?0:2;
            default -> 1;
        };
    }
    int cable(){return switch(kind){
        case "cable_copper" -> 4;
        case "cable_cat5" -> 8;
        case "cable_cat6" -> 16;
        case "cable_cat7" -> 32;
        case "cable_cat8" -> 64;
        case "cable_fiber" -> 128;
        case "cable_advanced" -> 256;
        case "cable_quantum" -> 512;
        default -> 0;
    };}
    String location(int slot){
        return server().dimension().location()+"/"+worldPosition.asLong()+"/"+identity+"/"+slot;
    }
    static void tell(ServerPlayer player,String message){
        player.displayClientMessage(Component.literal(message),true);
    }
    void use(ServerPlayer player,ItemStack held,Direction side){use(player,held,side,0.5);}
    void use(ServerPlayer player,ItemStack held,Direction side,double height){
        if(!canOpen(player.getUUID()) || player.isSpectator()){tell(player,"Acesso restrito ao proprietário");return;}
        if(is("terminal")&&owner.equals(player.getUUID())&&held.is(Items.NAME_TAG)&&held.has(DataComponents.CUSTOM_NAME)){
            String name=held.getHoverName().getString();
            var other=server().getServer().getPlayerList().getPlayerByName(name);
            if(other==null||other==player){tell(player,"Use a etiqueta com o nome de outro jogador online");return;}
            if(terminalUsers.remove(other.getUUID()))tell(player,"Acesso revogado · "+name);
            else{terminalUsers.add(other.getUUID());tell(player,"Acesso completo ao terminal · "+name);}
            setChanged();return;
        }
        if(Pg25Tower.part(kind)){
            var handler=Pg25Tower.fluid(this,side);
            if(handler!=null&&!held.isEmpty()&&net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(player,net.minecraft.world.InteractionHand.MAIN_HAND,handler))return;
            tell(player,"Torre PG25 · "+(Pg25Tower.controller(this)!=null?"Conectada":"Estrutura incompleta"));return;
        }
        if(Pg25Tower.isTower(kind)&&(!held.isEmpty()||side!=Pg25Mixer.front(this))){
            tell(player,"Use o painel frontal e as conexões traseiras");return;
        }
        if(Pg25Mixer.part(kind)){
            var handler=Pg25Mixer.fluid(this,side);
            if(handler!=null&&!held.isEmpty()&&net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(player,net.minecraft.world.InteractionHand.MAIN_HAND,handler))return;
            tell(player,"Porta do misturador · "+(Pg25Mixer.controller(this)!=null?"Conectada":"Estrutura incompleta"));
            return;
        }
        if(is(Pg25Mixer.ID)&&(!held.isEmpty()||side!=Pg25Mixer.front(this))){
            tell(player,"Use o painel frontal e as conexões traseiras");return;
        }
        if(Automation.device(this)&&!held.isEmpty()&&!held.is(Guide.item("analyzer"))){
            sample=held.copyWithCount(1);setChanged();tell(player,"Alvo · "+sample.getHoverName().getString());return;
        }
        if(is("circuit_press")&&!held.isEmpty()&&!held.is(Guide.item("analyzer"))){
            Progression.press(this,player,held);return;
        }
        if(held.getItem() instanceof WirelessTerminal && (is("terminal")||is("patterns"))){
            WirelessTerminal.bind(player,this,held);return;
        }
        if(held.is(Guide.item("analyzer"))){
            if(cable()>0 && smart && player.isShiftKeyDown()){
                smart=false;setChanged();player.getInventory().placeItemBackInInventory(Guide.item("smart_module").getDefaultInstance());
            }else player.openMenu(new SimpleMenuProvider((id,inv,p)->new TerminalMenu(id,inv,this,false,true),Component.literal("Analisador")));
            return;
        }
        if(upgrades.length==7){
            if(EnergyRoute.rate(held)>0){
                if(upgrades[6].isEmpty()){upgrades[6]=held.split(1);setChanged();Grid.invalidate();}
                tell(player,(FaceEnergy.output(this)?"Saída":"Entrada")+" · "+FaceEnergy.rate(this)+" FE/t");return;
            }
            if(player.isShiftKeyDown() && held.isEmpty() && !upgrades[6].isEmpty()){
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,upgrades[6]);
                upgrades[6]=ItemStack.EMPTY;setChanged();Grid.invalidate();return;
            }
            if(!is("provider"))for(int i=5;i>=4;i--){
                var type=Guide.item(i==4?"fluid_card":"chemical_card");
                if(held.is(type)){
                    if(upgrades[i].isEmpty()){upgrades[i]=held.split(1);setChanged();}
                    tell(player,upgrades[i].getHoverName().getString()+" instalado");return;
                }
                if(player.isShiftKeyDown() && held.isEmpty() && !upgrades[i].isEmpty()){
                    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,upgrades[i]);
                    upgrades[i]=ItemStack.EMPTY;setChanged();return;
                }
            }
        }
        if(modularFront()&&side==getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite()){
            var root=Cabinet.head(this);
            int slot=Cabinet.psuSlot(Cabinet.netPort(this));
            if(is("server_rack")||slot>0){
                if(held.isEmpty()&&!player.isShiftKeyDown())
                    player.openMenu(new SimpleMenuProvider((id,inv,p)->new Panel(id,inv,root,false,false),root.getBlockState().getBlock().getName()));
                else{
                    if(this==root&&!Cabinet.formed(root))slot=height>=2.0/3?0:height>=1.0/3?1:2;
                    ServerRack.interactRear(root,player,held,slot);
                }
                return;
            }
        }
        if(Cabinet.root(this)||Cabinet.shelf(this)){
            if(side!=getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)){
                tell(player,"Acesse pela frente do gabinete");return;
            }
            if(!Cabinet.accessible(this)){
                if(held.isEmpty() && player.isShiftKeyDown())Cabinet.toggle(this);
                else tell(player,"Shift + clique com a mão vazia na frente para abrir");
                return;
            }
        }
        if(held.isEmpty() && !player.isShiftKeyDown() && !ThermalProcess.processor(kind) && !drive() && cable()==0 &&
            !is("terminal")&&!is("patterns")&&!is("generator")&&!is("importer")&&!is("exporter")){
            player.openMenu(new SimpleMenuProvider((id,inv,p)->new Panel(id,inv,this,false),getBlockState().getBlock().getName()));
            return;
        }
        if(modularFront() && (ServerRack.hardware(this)>0 || !held.isEmpty()&&ServerRack.index(Guide.key(held.getItem()))>=0)){
            ServerRack.interactShelf(this,player,held);return;
        }
        if(is("provider")){
            if(held.is(Guide.item("capacity_card"))||held.is(Guide.item("acceleration_card"))){
                for(int i=0;i<4;i++)if(upgrades[i].isEmpty()){card(i,held,player);break;}
            }else if(held.isEmpty() && player.isShiftKeyDown()){
                for(int i=3;i>=0;i--)if(!upgrades[i].isEmpty()){
                    if(!card(i,held,player)){tell(player,"Sem espaço ou padrões excedentes");return;}break;
                }
            }else if(held.isEmpty()){blocking=!blocking;setChanged();}
            tell(player,"Padrões "+recipes.size()+"/"+patternLimit()+" · "+providerSpeed()+"x · Bloqueio "+(blocking?"ativo":"inativo"));return;
        }
        if(thermal!=null){
            thermal.use(player,held);return;
        }
        if(ServerRack.coolingPart(this)){
            tell(player,is("heat_sink")?"Dissipador · 96":"Circuito térmico · conecte o chiller, a bomba e o radiador em anel");
            return;
        }
        if(is("link_hub") || is("data_switch")){
            var grid=Grid.scan(this);
            tell(player,is("data_switch")?"DATA · entrada traseira · "+grid.loads.getOrDefault(this,0)+"/512 · "+grid.reason(this):grid.reason(this));return;
        }
        if(cable()>0 && held.is(Guide.item("smart_module"))){
            if(!smart){smart=true;held.shrink(1);setChanged();}
            tell(player,readout());return;
        }
        if(cable()>0 && EnergyRoute.rate(held)>0){
            if(!module.isEmpty()){tell(player,"Retire o cartão com Shift e mão vazia");return;}
            module=held.split(1);setChanged();Grid.invalidate();server().invalidateCapabilities(worldPosition);
            tell(player,"Energia · "+EnergyRoute.rate(module)+" FE/t");return;
        }
        if(cable()>0 && held.isEmpty() && player.isShiftKeyDown() && !module.isEmpty()){
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,module);
            module=ItemStack.EMPTY;setChanged();Grid.invalidate();server().invalidateCapabilities(worldPosition);return;
        }
        if(cable()>0 && held.getItem() instanceof DyeItem dye){
            int color=dye.getDyeColor().getTextureDiffuseColor() | 0xff000000;
            if(color!=paint){
                paint=color;
                if(!player.isCreative())held.shrink(1);
                setChanged();
                server().sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
            }
            return;
        }
        var data=Storage.get(server());
        if(drive()){
            if(held.is(Reservoir.cell())){
                if(!module.isEmpty()){tell(player,"Reservatório ocupado");return;}
                module=held.split(1);setChanged();tell(player,"Reservatório antigo · apenas retirada");return;
            }
            if(held.isEmpty() && player.isShiftKeyDown() && Reservoir.installed(this)){
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,module);module=ItemStack.EMPTY;setChanged();return;
            }
            if(Reservoir.specialized(held)){
                for(int i=0;i<8;i++)if(Reservoir.install(this,i,held)){
                    tell(player,"SSD instalado na baia "+(i+1));return;
                }
                tell(player,"Oito baias ocupadas");return;
            }
            if(Nexus.tier(held)>=0){
                for(int i=0;i<8;i++) if(bays[i].isEmpty()){
                    var d=data.insert(this,i,held);
                    tell(player,d==null?"Disco indisponível ou já montado":"SSD instalado na baia "+(i+1));
                    return;
                }
                tell(player,"Oito baias ocupadas");
            } else open(player,"Nexus · Transferir SSD");
            return;
        }
        if(is("generator")){
            if(held.isEmpty()){open(player,"Nexus · Gerador");return;}
            if((held.is(Items.COAL)||held.is(Items.CHARCOAL)) && fuel<=990000){
                fuel+=10000;
                held.shrink(1);
                setChanged();
            }
            tell(player,"Gerador · "+fuel+" FE · use carvão");
            return;
        }
        if(is("mini_rack") && held.isEmpty() && player.isShiftKeyDown()){
            server().setBlockAndUpdate(worldPosition,getBlockState().cycle(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN));
            return;
        }
        if(is("mini_rack") && held.is(Nexus.ITEMS_REF.get("compute_basic").get()) && module.isEmpty()){
            server().setBlockAndUpdate(worldPosition,getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED,true));
            module=held.split(1);setChanged();tell(player,"Servidor Basic · 6/6 U");return;
        }
        if(is("mini_rack") && !recipes.isEmpty()){
            tell(player,recipes.size()+" etapas · próxima "+recipes.getFirst()+" · cancele no terminal de padrões");
            return;
        }
        if(is("importer")||is("exporter")||is("external")){
            if(ResourceBus.isBus(this) && (!held.isEmpty() || !player.isShiftKeyDown())){
                if(held.is(Nexus.ITEMS_REF.get("capacity_card").get()) || held.is(Nexus.ITEMS_REF.get("acceleration_card").get())){
                    for(int k=0;k<4;k++)if(card(k,held,player))return;
                    tell(player,"Sem vaga para cartão");return;
                }
                if(!held.isEmpty())for(int k=0;k<capacity();k++)if(filters[k].isEmpty()){
                    if(!ResourceBus.sample(this,k,held,true))ResourceBus.sample(this,k,held,false);
                    break;
                }
                open(player,is("importer")?"Importador":"Exportador");return;
            }else {
                face=side.getOpposite();
                server().setBlockAndUpdate(worldPosition,getBlockState().setValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,side));
            }
            setChanged();
            tell(player,"Inventário em "+face);
            return;
        }
        if(is("terminal")||is("patterns")){
            var net=Grid.scan(this);
            if(!net.online(this)){tell(player,net.reason(this));return;}
            open(player,is("patterns")?"Nexus · Padrões":"Nexus · Estoque");
            return;
        }
        var net=Grid.scan(this);
        tell(player,net.reason(this)+(cable()>0?" · "+EnergyRoute.rate(module)+" FE/t":"")+(is("provider")?" · "+recipes.size()+"/"+patternLimit()+" padrões":""));
    }
    void open(ServerPlayer player,String name){
        open(player,name,is("patterns"));
    }
    void openPatterns(ServerPlayer player){
        open(player,"Nexus · Padrões",true);
    }
    void open(ServerPlayer player,String name,boolean patterns){
        player.openMenu(new SimpleMenuProvider((id,inv,p)->drive()?new Panel(id,inv,this,false):new TerminalMenu(id,inv,this,patterns),Component.literal(name)));
    }

    void tick(){
        if(thermal!=null){
            if(server().getGameTime()%20==0)thermal.tick();
            return;
        }
        if(is("generator")){
            if(fuel>0){
                int n=energy.receiveEnergy(Math.min(100,fuel),false);
                if(n>0){fuel-=n;setChanged();}
            }
            return;
        }
        if(server().getGameTime()%5!=0)return;
        if(is("level_emitter")){
            // A disconnected emitter is not visited by the controller's worker loop.
            var state=getBlockState();
            if(state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED)
                && (sample.isEmpty() || requireSignal && !server().hasNeighborSignal(worldPosition) || !Grid.scan(this).online(this)))
                server().setBlockAndUpdate(worldPosition,state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED,false));
            return;
        }
        if(is("server_rack")){
            if(server().getGameTime()%10==0)ServerRack.service(this);
            if(!running)return;
        }
        if(server().getGameTime()%10!=0){
            if(activeUntil>=server().getGameTime()){
                var grid=Grid.scan(this);
                if(grid.controller==this)grid.runWorkers(false,true);
            }
            return;
        }
        Grid g=Grid.scan(this);
        if(g.controller!=this)return;
        for(var cable:g.nodes)if(cable.cable()>0 && cable.smart){
            cable.localLoad=g.loads.getOrDefault(cable,0);cable.measured=server().getGameTime();
        }
        int cost=10+g.used*10;
        if(is("server_rack")){g.runWorkers(true,true);return;}
        if(power.getEnergyStored()<cost){activeUntil=-1;return;}
        spend(cost);
        // Menu synchronization can run just before this controller on the next billing tick.
        activeUntil=server().getGameTime()+10;
        g.runWorkers(true,true);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider reg){
        super.saveAdditional(tag,reg);
        if(thermal!=null)thermal.save(tag,reg);
        if(is("server_rack")){tag.putInt("thermal",temperature);tag.putBoolean("trip",tripped);}
        tag.putUUID("owner",owner);
        tag.putUUID("identity",identity);
        ListTag allowed=new ListTag();terminalUsers.forEach(id->allowed.add(NbtUtils.createUUID(id)));tag.put("terminalUsers",allowed);
        tag.putInt("priority",priority);tag.putInt("threshold",threshold);tag.putBoolean("signalRequired",requireSignal);
        if(!sample.isEmpty())tag.put("sample",sample.save(reg));
        tag.putBoolean("energyOut",energyOut);tag.putInt("fuel",fuel);tag.putBoolean("smart",smart);
        tag.putInt("paint",paint);
        tag.putInt("fluidSent",fluidSent);tag.putInt("partSent",partSent);
        tag.putInt("partReceived",partReceived);tag.putInt("collected",collected);
        tag.putInt("sent",sent);tag.putInt("delivered",delivered);
        if(furnace!=null)tag.putLong("furnace",furnace.asLong());
        tag.putInt("energy",power.getEnergyStored());
        tag.putInt("face",face.get3DDataValue());
        for(int i=0;i<8;i++) if(!bays[i].isEmpty())tag.put("bay"+i,bays[i].save(reg));
        if(rear.length>0)tag.putBoolean("rearHardware",true);
        for(int i=0;i<rear.length;i++)if(!rear[i].isEmpty())tag.put("rear"+i,rear[i].save(reg));
        if(!module.isEmpty())tag.put("module",module.save(reg));
        if(!recovery.isEmpty()){
            var pending=new ListTag();
            for(var stack:recovery)pending.add(stack.save(reg));
            tag.put("hardwareRecovery",pending);
        }
        for(int i=0;i<upgrades.length;i++)if(!upgrades[i].isEmpty())tag.put("upgrade"+i,upgrades[i].save(reg));
        for(int k=0;k<capacity();k++)if(!filters[k].isEmpty()){
            String suffix=k==0?"":""+k;
            tag.put("filter"+suffix,filters[k].save(reg));tag.putInt("filterKind"+suffix,kinds[k]);
        }
        ListTag patterns=new ListTag();
        recipes.forEach(id->patterns.add(StringTag.valueOf(id)));
        tag.put("recipes",patterns);
        tag.putInt("totalSteps",totalSteps);tag.putBoolean("blocking",blocking);tag.putBoolean("paused",paused);tag.putBoolean("notifyDone",notifyDone);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider reg){
        super.loadAdditional(tag,reg);
        if(thermal!=null)thermal.load(tag,reg);
        temperature=Math.clamp(tag.getInt("thermal"),25,100);tripped=tag.getBoolean("trip");
        running=false;activeUntil=-1;
        paint=tag.contains("paint")?tag.getInt("paint"):-1;
        if(tag.hasUUID("owner"))owner=tag.getUUID("owner");
        if(tag.hasUUID("identity"))identity=tag.getUUID("identity");
        terminalUsers.clear();for(var v:tag.getList("terminalUsers",Tag.TAG_INT_ARRAY))terminalUsers.add(NbtUtils.loadUUID(v));
        priority=Math.clamp(tag.getInt("priority"),-9,9);
        threshold=tag.contains("threshold")?Math.clamp(tag.getInt("threshold"),1,65536):64;
        requireSignal=tag.getBoolean("signalRequired");sample=ItemStack.parseOptional(reg,tag.getCompound("sample"));
        energyOut=tag.getBoolean("energyOut");fuel=tag.getInt("fuel");smart=tag.getBoolean("smart");
        delivered=Math.clamp(tag.getInt("delivered"),0,64000);
        sent=Math.clamp(tag.getInt("sent"),0,9);
        fluidSent=Math.clamp(tag.getInt("fluidSent"),0,Reservoir.LIMIT);
        partSent=Math.clamp(tag.getInt("partSent"),0,Reservoir.LIMIT);
        partReceived=Math.clamp(tag.getInt("partReceived"),0,Reservoir.LIMIT);
        collected=Math.clamp(tag.getInt("collected"),0,2);
        furnace=tag.contains("furnace")?BlockPos.of(tag.getLong("furnace")):null;
        power.deserializeNBT(reg,IntTag.valueOf(Math.clamp(tag.getInt("energy"),0,power.getMaxEnergyStored())));
        face=Direction.from3DDataValue(tag.getInt("face"));
        for(int i=0;i<8;i++)bays[i]=ItemStack.parseOptional(reg,tag.getCompound("bay"+i));
        for(int i=0;i<rear.length;i++){
            rear[i]=ItemStack.parseOptional(reg,tag.getCompound("rear"+i));
            int legacy=i+ServerRack.REAR_START;
            var stack=bays[legacy];
            if(!tag.getBoolean("rearHardware")&&rear[i].isEmpty()&&!stack.isEmpty()
                &&ServerRack.index(Guide.key(stack.getItem()))==ServerRack.componentType(legacy)){
                rear[i]=bays[legacy];
                bays[legacy]=ItemStack.EMPTY;
            }
        }
        module=ItemStack.parseOptional(reg,tag.getCompound("module"));
        if(is("server_rack")){
            recovery.clear();
            for(var saved:tag.getList("hardwareRecovery",Tag.TAG_COMPOUND))
                ItemStack.parse(reg,saved).ifPresent(recovery::add);
            // Keep SSDs in their original slots. Only the former dedicated bays are migrated.
            for(int i=0;i<ServerRack.REAR_START;i++){
                var stack=bays[i];
                if(stack.isEmpty()||ServerRack.index(Guide.key(stack.getItem()))!=i)continue;
                recovery.add(stack);
                bays[i]=ItemStack.EMPTY;
            }
            if(module.isEmpty()&&!hasBays()&&!recovery.isEmpty()&&!tag.contains("hardwareRecovery")){
                module=recovery.getFirst().split(1);
                if(recovery.getFirst().isEmpty())recovery.removeFirst();
            }
        }
        if(cabinetDrive())visibleBays=bayMask();
        for(int i=0;i<upgrades.length;i++)upgrades[i]=ItemStack.parseOptional(reg,tag.getCompound("upgrade"+i));
        for(int k=0;k<capacity();k++){
            String suffix=k==0?"":""+k;
            filters[k]=ItemStack.parseOptional(reg,tag.getCompound("filter"+suffix));
            kinds[k]=Math.clamp(tag.getInt("filterKind"+suffix),0,2);
        }
        // Shelves may not be loaded yet. Bound the saved total by six tier-6 RAM positions.
        totalSteps=Math.clamp(tag.getInt("totalSteps"),0,is("server_rack")?6*6*256:256);
        blocking=tag.getBoolean("blocking");paused=tag.getBoolean("paused");notifyDone=tag.getBoolean("notifyDone");
        recipes.clear();
        tag.getList("recipes",Tag.TAG_STRING).forEach(t->recipes.add(t.getAsString()));
    }
}
