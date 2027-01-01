package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.capabilities.Capabilities;
import appeng.api.parts.PartHelper;
import appeng.api.storage.StorageCells;
import appeng.api.stacks.*;
import appeng.api.networking.security.IActionSource;
import appeng.api.config.Actionable;
import appeng.core.definitions.*;
import appeng.blockentity.storage.DriveBlockEntity;
import sonar.fluxnetworks.common.connection.FluxNetworkData;
import sonar.fluxnetworks.common.device.TileFluxDevice;
import sonar.fluxnetworks.api.network.SecurityLevel;

@GameTestHolder("nexus")
@PrefixGameTestTemplate(false)
public final class ParityTests {
    // Development-only machine. Each face exposes a distinct capability, never bundled in the mod.
    @net.neoforged.fml.common.EventBusSubscriber(modid=Nexus.ID,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
    public static final class Fixture {
        static BlockPos at,battery,consumer,other;
        static net.neoforged.neoforge.energy.EnergyStorage source,sink,unused;
        static net.neoforged.neoforge.items.ItemStackHandler top,left,bottom;
        static net.neoforged.neoforge.fluids.capability.templates.FluidTank back;
        static ChemicalCell right,front;
        @net.neoforged.bus.api.SubscribeEvent public static void register(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e){
            var block=net.minecraft.world.level.block.Blocks.MAGENTA_GLAZED_TERRACOTTA;
            e.registerBlock(Capabilities.EnergyStorage.BLOCK,(l,p,s,b,side)->p.equals(battery)?source:p.equals(consumer)?sink:p.equals(other)?unused:null,block);
            e.registerBlock(Capabilities.ItemHandler.BLOCK,(l,p,s,b,side)->!p.equals(at)?null:
                side==Direction.UP?top:side==Direction.EAST?left:side==Direction.DOWN?bottom:null,block);
            e.registerBlock(Capabilities.FluidHandler.BLOCK,(l,p,s,b,side)->p.equals(at)&&side==Direction.SOUTH?back:null,block);
            e.registerBlock(mekanism.common.capabilities.Capabilities.CHEMICAL.block(),(l,p,s,b,side)->!p.equals(at)?null:
                side==Direction.WEST?right:side==Direction.NORTH?front:null,block);
        }
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void facePower(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(14);
        var ctrl=nx(l,p,"controller");ctrl.activeUntil=l.getGameTime()+20;
        var input=nx(l,p.west(),"importer");input.face=Direction.WEST;
        var cable=nx(l,p.east(),"cable_copper");
        var out=nx(l,p.east(2),"provider_face");out.face=Direction.EAST;
        l.setBlockAndUpdate(out.getBlockPos(),out.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,Direction.WEST));
        Fixture.battery=p.west(2);Fixture.consumer=p.east(3);Fixture.other=p.east(2).north();
        for(var at:List.of(Fixture.battery,Fixture.consumer,Fixture.other))
            l.setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.MAGENTA_GLAZED_TERRACOTTA.defaultBlockState());
        Fixture.source=new net.neoforged.neoforge.energy.EnergyStorage(10000,10000,10000,10000);
        Fixture.sink=new net.neoforged.neoforge.energy.EnergyStorage(10000);
        Fixture.unused=new net.neoforged.neoforge.energy.EnergyStorage(10000);
        input.upgrades[6]=Guide.item("energy_card_1").getDefaultInstance();
        Grid.invalidate();Grid.scan(ctrl).automate();
        h.assertTrue(Fixture.source.getEnergyStored()==10000,"no output card");
        out.upgrades[6]=Guide.item("energy_card_2").getDefaultInstance();
        Grid.invalidate();var g=Grid.scan(ctrl);g.automate();g.automate();
        h.assertTrue(Fixture.sink.getEnergyStored()==3200 && Fixture.source.getEnergyStored()==6800 && Fixture.unused.getEnergyStored()==0,"one shared limit and one selected machine");
        h.assertTrue(out.serves(Fixture.consumer)&&!out.serves(Fixture.other)&&cable.module.isEmpty(),"face selection, bare cable");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void routedBatch(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(12);
        var ctrl=nx(l,p,"controller");ctrl.activeUntil=l.getGameTime()+50;
        var rack=nx(l,p.west(),"mini_rack");rack.module=Guide.item("compute_basic").getDefaultInstance();
        var drive=nx(l,p.east(),"drive");var prov=nx(l,p.above(),"provider");
        Fixture.at=p.above(2);
        Fixture.top=new net.neoforged.neoforge.items.ItemStackHandler(2);
        Fixture.left=new net.neoforged.neoforge.items.ItemStackHandler(2);
        Fixture.bottom=new net.neoforged.neoforge.items.ItemStackHandler(2);
        Fixture.back=new net.neoforged.neoforge.fluids.capability.templates.FluidTank(1000);
        Fixture.right=new ChemicalCell(Reservoir.ssd(true).getDefaultInstance());
        Fixture.front=new ChemicalCell(Reservoir.ssd(true).getDefaultInstance());
        l.setBlockAndUpdate(Fixture.at,net.minecraft.world.level.block.Blocks.MAGENTA_GLAZED_TERRACOTTA.defaultBlockState()
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
        var ext=nx(l,Fixture.at.south(),"external");ext.face=Direction.NORTH;
        ext.upgrades[4]=Guide.item("fluid_card").getDefaultInstance();
        var tap=new Reservoir.Port(ext,-2,false,ext.upgrades[4]);
        var bucket=Reservoir.exchange(tap,Items.WATER_BUCKET.getDefaultInstance(),false);
        h.assertTrue(bucket.is(Items.BUCKET)&&Fixture.back.getFluidAmount()==1000,"external water deposit");
        h.assertTrue(Reservoir.exchange(tap,bucket,true).is(Items.WATER_BUCKET)&&Fixture.back.isEmpty(),"external water return");
        ext.upgrades[4]=ItemStack.EMPTY;h.assertTrue(!tap.valid(),"removed card revokes access");
        l.removeBlock(ext.getBlockPos(),false);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var iron=new ItemStack(Items.IRON_INGOT);var red=new ItemStack(Items.REDSTONE);
        iron.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("Lot 25"));
        disk.put(Storage.encode(iron,l));disk.put(Storage.encode(red,l));
        var water=ProcessFluid.icon(ResourceLocation.parse("minecraft:water"),750);
        var h2=Infusion.icon(ResourceLocation.parse("mekanism:hydrogen"),80);
        var o2=Infusion.icon(ResourceLocation.parse("mekanism:oxygen"),40);
        var chem=nx(l,Fixture.at.west(),"external");chem.face=Direction.EAST;
        chem.upgrades[5]=Guide.item("chemical_card").getDefaultInstance();
        var port=new Reservoir.Port(chem,-2,true,chem.upgrades[5]);
        var empty=Reservoir.exchange(port,h2.copy(),false);
        h.assertTrue(!empty.isEmpty()&&Fixture.right.getChemicalInTank(0).getAmount()==80,"external chemical deposit");
        var full=Reservoir.exchange(port,empty,true);
        h.assertTrue(ItemStack.isSameItemSameComponents(full,h2)&&Fixture.right.getChemicalInTank(0).isEmpty(),"external chemical return");
        chem.upgrades[5]=ItemStack.EMPTY;h.assertTrue(!port.valid(),"chemical revoke");
        l.removeBlock(chem.getBlockPos(),false);
        drive.bays[1]=water.copy();drive.bays[2]=h2.copy();drive.bays[3]=o2.copy();
        var result=new ItemStack(Items.COMPARATOR);
        var route=new PatternRoute();
        route.values[0]=17;route.values[1]=13;route.values[2]=4;route.values[3]=6;route.values[4]=3;
        route.values[9]=18;route.values[10]=3;
        var key=route.encode(MachinePattern.encode(new ItemStack[]{iron,red,water,h2,o2},result,null,0,null,0,new ItemStack[]{o2}));
        var task=MachinePattern.decode(key);prov.recipes.add(key);var grid=Grid.scan(rack);
        h.assertTrue(task!=null && Manufacturing.order(grid,key,1).startsWith("Pedido aceito"),"plan routed mixture");
        for(int i=0;i<5;i++)h.assertTrue(!task.step(grid,rack,key),"premature completion");
        h.assertTrue(ItemStack.isSameItemSameComponents(Fixture.top.getStackInSlot(1),iron)
            &&Fixture.left.getStackInSlot(0).is(Items.REDSTONE)&&Fixture.back.getFluidAmount()==750
            &&Fixture.right.getChemicalInTank(0).getAmount()==80&&Fixture.front.getChemicalInTank(0).getAmount()==40,"six sides");
        Fixture.bottom.setStackInSlot(1,result.copy());
        h.assertTrue(!task.step(grid,rack,key)&&task.step(grid,rack,key)&&disk.find(result).count==1
            &&Fixture.front.getChemicalInTank(0).isEmpty()&&Infusion.available(grid,ResourceLocation.parse("mekanism:oxygen"))==40,"chemical return");
        Fixture.at=null;
        System.out.println("ROUTES_PASS iron up #2, redstone east #1, 750 water south, 80 hydrogen west, 40 oxygen north, product down #2 and chemical return");
        h.succeed();
    }
    static final String HOUSE="village/plains/houses/plains_small_house_1";
    static final IActionSource SRC=IActionSource.empty();
    static final Actionable SIM=Actionable.SIMULATE, DO=Actionable.MODULATE;
    static BlockEntity block(ServerLevel l, BlockPos p,String id){
        var b=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        if(b==net.minecraft.world.level.block.Blocks.AIR)throw new AssertionError(id);
        l.setBlockAndUpdate(p,b.defaultBlockState());
        return Objects.requireNonNull(l.getBlockEntity(p),id);
    }
    static Device nx(ServerLevel l,BlockPos p,String id){return (Device)block(l,p,"nexus:"+id);}
    static void pair(GameTestHelper h,String name,long a,long n,long expected){
        System.out.println("PARITY "+name+" ae="+a+" nexus="+n+" expected="+expected);
        h.assertTrue(a==expected && n==expected,name+" "+a+" / "+n);
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE)
    public static void cells(GameTestHelper h){
        System.out.println("PARITY suite="+GameTestRegistry.getAllTestFunctions().stream().map(TestFunction::testName).sorted().toList());
        var l=h.getLevel();var v=nx(l,h.absolutePos(new BlockPos(2,2,2)),"drive");
        var store=Storage.get(l);
        var n=store.insert(v,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var cell=AEItems.ITEM_CELL_1K.stack();
        var a=StorageCells.getCellInventory(cell,null);
        var s=new ItemStack(Items.IRON_INGOT,64);var k=AEItemKey.of(s);
        pair(h,"simulate",a.insert(k,64,SIM,SRC),n.fit(s,64),64);
        pair(h,"unchanged",a.extract(k,64,SIM,SRC),n.total(),0);
        pair(h,"deposit",a.insert(k,64,DO,SRC),n.put(Storage.encode(s,l)),64);
        n.take(n.find(s),17);a.extract(k,17,DO,SRC);
        pair(h,"remaining",a.extract(k,100,SIM,SRC),n.total(),47);
        a.persist();
        var copy=ItemStack.parseOptional(l.registryAccess(),(net.minecraft.nbt.CompoundTag)cell.save(l.registryAccess()));
        a=StorageCells.getCellInventory(copy,null);
        var detached=store.eject(v,0);n=store.insert(v,1,detached);
        pair(h,"remount",a.extract(k,64,SIM,SRC),n.total(),47);
        n.take(n.find(s),47);
        pair(h,"withdraw",a.extract(k,47,DO,SRC),47-n.total(),47);
        pair(h,"empty",a.extract(k,1,DO,SRC),n.total(),0);
        long put=0;
        for(int i=0;i<140;i++)put+=n.put(Storage.encode(s,l));
        pair(h,"capacity1k",a.insert(k,8960,DO,SRC),put,8128);
        pair(h,"overflow",a.insert(k,1,DO,SRC),n.put(Storage.encode(s,l)),0);
        var d=store.insert(v,2,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var ae=StorageCells.getCellInventory(AEItems.ITEM_CELL_1K.stack(),null);
        long types=0;
        for(int i=0;i<64;i++){
            var t=new ItemStack(Items.IRON_SWORD);
            t.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("Blade "+i));
            types+=ae.insert(AEItemKey.of(t),1,DO,SRC);d.put(Storage.encode(t,l));
        }
        pair(h,"variantLimit",types,d.entries.size(),63);
        var first=d.entries.getFirst().sample;
        pair(h,"existingVariant",ae.insert(AEItemKey.of(first),1,DO,SRC),d.put(Storage.encode(first,l)),1);
        var fluid=StorageCells.getCellInventory(AEItems.FLUID_CELL_1K.stack(),null);
        var water=AEFluidKey.of(net.minecraft.world.level.material.Fluids.WATER);
        var f=Reservoir.ssd(false).getDefaultInstance();
        var handler=f.getCapability(Capabilities.FluidHandler.ITEM);
        var bucket=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000);
        var exec=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        pair(h,"waterIn",fluid.insert(water,1000,DO,SRC),handler.fill(bucket,exec),1000);
        pair(h,"waterOut",fluid.extract(water,1000,DO,SRC),handler.drain(1000,exec).getAmount(),1000);
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=180)
    public static void powah(GameTestHelper h){power(h,false);}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=180)
    public static void flux(GameTestHelper h){power(h,true);}
    static void power(GameTestHelper h,boolean wireless){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(1,2,2));
        var controller=nx(l,p,"controller");var cable=nx(l,p.east(),"cable_copper");
        var target=p.east(2);
        var source=wireless?target.above(2):target;
        var cell=(owmii.powah.block.energycell.EnergyCellTile)block(l,source,"powah:energy_cell_starter");
        var energy=cell.getEnergy();
        int input=10000;
        h.runAfterDelay(4,()->{
            cell.getSideConfig().setType(wireless?Direction.DOWN:Direction.WEST,owmii.powah.lib.logistics.Transfer.EXTRACT);
            energy.setStored(input);
            System.out.println("PARITY source "+energy.getStored()+" capacity "+energy.getCapacity());
        });
        var net=wireless?FluxNetworkData.getInstance().createNetwork(FakePlayerFactory.getMinecraft(l),"NexusTest",0x228844,SecurityLevel.PUBLIC,""):null;
        TileFluxDevice plug=wireless?(TileFluxDevice)block(l,source.below(),"fluxnetworks:flux_plug"):null;
        TileFluxDevice point=wireless?(TileFluxDevice)block(l,target,"fluxnetworks:flux_point"):null;
        if(wireless){plug.connect(net);point.connect(net);}
        int[] paid={0};
        long[] lastCharge={-1};
        Runnable meter=()->{
            if(controller.activeUntil>lastCharge[0]){
                lastCharge[0]=controller.activeUntil;paid[0]+=10;
            }
        };
        h.onEachTick(meter);
        h.runAfterDelay(20,()->{
            h.assertTrue(controller.power.getEnergyStored()==0 && l.getCapability(Capabilities.EnergyStorage.BLOCK,p.east(),Direction.EAST)==null,"unpowered cable");
            cable.owner=FakePlayerFactory.getMinecraft(l).getUUID();controller.owner=cable.owner;
            cable.use(FakePlayerFactory.getMinecraft(l),Guide.item("energy_card_1").getDefaultInstance(),Direction.UP);
            h.assertTrue(l.getCapability(Capabilities.EnergyStorage.BLOCK,p.east(),Direction.EAST)!=null,"energy port");
        });
        h.runAfterDelay(90,()->{
            meter.run();int left=(int)energy.getStored(),got=controller.power.getEnergyStored();
            System.out.println("PARITY "+(wireless?"Flux":"Powah")+" input="+input+" left="+left+" stored="+got+" billed="+paid[0]);
            if(wireless)FluxNetworkData.getInstance().deleteNetwork(net);
            h.assertTrue(left==0 && got>0 && got+paid[0]==input-left,"FE "+got+" / "+(input-left));
            h.succeed();
        });
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1000)
    public static void ironFurnace(GameTestHelper h){runMachine(h,"ironfurnaces:iron_furnace");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1000)
    public static void bronzeFurnace(GameTestHelper h){runMachine(h,"modern_industrialization:bronze_furnace");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1000)
    public static void infuser(GameTestHelper h){runMachine(h,"mekanism:metallurgic_infuser");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1000)
    public static void vanillaFurnace(GameTestHelper h){runMachine(h,"minecraft:furnace");}
    static void runMachine(GameTestHelper h,String id){
        var l=h.getLevel();var fake=FakePlayerFactory.getMinecraft(l);
        var p=h.absolutePos(new BlockPos(2,2,2));var q=p.above(10);
        boolean mek=id.startsWith("mekanism");
        var in=mek?Items.COPPER_INGOT:Items.RAW_IRON;
        var out=mek?BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:alloy_infused")):Items.IRON_INGOT;
        for(var pos:List.of(p,q)){
            var be=block(l,pos,id);
            if(mek){
                var inf=(mekanism.common.tile.machine.TileEntityMetallurgicInfuser)be;
                for(var type:List.of(mekanism.common.lib.transmitter.TransmissionType.ITEM,mekanism.common.lib.transmitter.TransmissionType.CHEMICAL)){
                    var config=inf.getConfig().getConfig(type);
                    for(var side:mekanism.api.RelativeSide.values()){
                        config.setDataType(type==mekanism.common.lib.transmitter.TransmissionType.ITEM?
                            mekanism.common.tile.component.config.DataType.INPUT_OUTPUT:mekanism.common.tile.component.config.DataType.INPUT,side);
                        inf.getConfig().sideChanged(type,side);
                    }
                }
                inf.getEnergyContainer().setEnergy(inf.getEnergyContainer().getMaxEnergy());
                var port=l.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(),pos,Direction.WEST);
                var red=mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.parse("mekanism:redstone"));
                h.assertTrue(port.insertChemical(new mekanism.api.chemical.ChemicalStack(red,10),mekanism.api.Action.EXECUTE).isEmpty(),"chemical");
            }else if(id.startsWith("modern")){
                var steam=BuiltInRegistries.FLUID.get(ResourceLocation.parse("modern_industrialization:steam"));
                var tank=l.getCapability(Capabilities.FluidHandler.BLOCK,pos,Direction.WEST);
                h.assertTrue(tank!=null && tank.fill(new net.neoforged.neoforge.fluids.FluidStack(steam,16000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE)>0,"steam");
            }else{
                if(be instanceof ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase iron){
                    System.out.println("PARITY Iron default slots west="+iron.IgetSlotsForFace(Direction.WEST).length);
                    for(var face:List.of(Direction.WEST,Direction.UP,Direction.DOWN))
                        iron.furnaceSettings.set(ironfurnaces.util.DirectionUtil.getId(face),face==Direction.DOWN?2:1);
                    l.invalidateCapabilities(pos);
                }
                var side=l.getCapability(Capabilities.ItemHandler.BLOCK,pos,Direction.WEST);
                h.assertTrue(side!=null && net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(side,new ItemStack(Items.COAL),false).isEmpty(),"coal");
            }
        }
        var ctl=nx(l,p.east(),"controller");var drive=nx(l,p.east(2),"drive");
        ctl.power.receiveEnergy(100000,false);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var send=nx(l,p.above(),"exporter");var receive=nx(l,p.below(),"importer");
        send.face=Direction.DOWN;receive.face=Direction.UP;
        for(var z:List.of(p.above(),p.below()))nx(l,z.east(),"cable_cat5");
        send.filters[0]=new ItemStack(in);receive.filters[0]=new ItemStack(out);
        disk.put(Storage.encode(new ItemStack(in),l));disk.put(Storage.encode(new ItemStack(Items.DIAMOND,2),l));
        var ad=(DriveBlockEntity)block(l,q.east(),"ae2:drive");
        block(l,q.east(2),"ae2:creative_energy_cell");
        for(var z:List.of(q.above(),q.below(),q.above().east(),q.below().east())){
            l.removeBlock(z,false);
            PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
        }
        var exp=PartHelper.setPart(l,q.above(),Direction.DOWN,fake,AEParts.EXPORT_BUS.get());
        var imp=PartHelper.setPart(l,q.below(),Direction.UP,fake,AEParts.IMPORT_BUS.get());
        exp.getConfig().setStack(0,new GenericStack(AEItemKey.of(in),1));
        imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(out),1));
        var cell=AEItems.ITEM_CELL_1K.stack();
        var storage=StorageCells.getCellInventory(cell,null);
        storage.insert(AEItemKey.of(in),1,DO,SRC);storage.insert(AEItemKey.of(Items.DIAMOND),2,DO,SRC);storage.persist();
        ad.getInternalInventory().setItemDirect(0,cell);
        int[] times={0,0,0,0};
        h.onEachTick(()->{
            var a=ad.getOriginalCellInventory(0);if(a==null)return;
            int t=(int)h.getTick();
            if(times[0]==0 && a.extract(AEItemKey.of(in),1,SIM,SRC)==0)times[0]=t;
            if(times[1]==0 && disk.find(new ItemStack(in))==null)times[1]=t;
            if(times[2]==0 && a.extract(AEItemKey.of(out),1,SIM,SRC)>0)times[2]=t;
            if(times[3]==0 && disk.find(new ItemStack(out))!=null)times[3]=t;
        });
        h.runAfterDelay(900,()->{
            var a=ad.getOriginalCellInventory(0);
            System.out.println("PARITY "+id+" ticks="+Arrays.toString(times)+" active="+exp.getGridNode().isActive()+"/"+imp.getGridNode().isActive());
            pair(h,id+" input",a.extract(AEItemKey.of(in),64,SIM,SRC),count(disk,in),0);
            pair(h,id+" output",a.extract(AEItemKey.of(out),64,SIM,SRC),count(disk,out),1);
            pair(h,id+" filter",a.extract(AEItemKey.of(Items.DIAMOND),64,SIM,SRC),count(disk,Items.DIAMOND),2);
            for(int y=-1;y<=1;y++)for(int x=0;x<=2;x++)l.removeBlock(q.above(y).east(x),false);
            h.succeed();
        });
    }
    static long count(Storage.Disk disk,Item i){
        var e=disk.find(new ItemStack(i));return e==null?0:e.count;
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1200)
    public static void sticks(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));var q=p.above(10);
        var ctrl=nx(l,p,"controller");ctrl.power.receiveEnergy(90000,false);
        var drive=nx(l,p.east(),"drive");
        var rack=nx(l,p.west(),"mini_rack");rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=nx(l,p.above(),"provider");nx(l,p.above(2),"fabricator");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG),l));
        var ad=(DriveBlockEntity)block(l,q,"ae2:drive");
        block(l,q.east(),"ae2:creative_energy_cell");
        block(l,q.west(),"ae2:1k_crafting_storage");
        var ap=(appeng.blockentity.crafting.PatternProviderBlockEntity)block(l,q.above(),"ae2:pattern_provider");
        block(l,q.above(2),"ae2:molecular_assembler");
        var cell=AEItems.ITEM_CELL_1K.stack();
        var base=StorageCells.getCellInventory(cell,null);
        base.insert(AEItemKey.of(Items.OAK_LOG),1,DO,SRC);base.persist();ad.getInternalInventory().setItemDirect(0,cell);
        int j=0;
        for(String key:List.of("minecraft:oak_planks","minecraft:stick")){
            var raw=l.getRecipeManager().byKey(ResourceLocation.parse(key)).orElseThrow();
            var recipe=new net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>(raw.id(),(net.minecraft.world.item.crafting.CraftingRecipe)raw.value());
            ItemStack[] inputs=new ItemStack[9];Arrays.fill(inputs,ItemStack.EMPTY);
            if(j==0)inputs[0]=new ItemStack(Items.OAK_LOG);
            else {inputs[0]=new ItemStack(Items.OAK_PLANKS);inputs[3]=new ItemStack(Items.OAK_PLANKS);}
            var result=raw.value().getResultItem(l.registryAccess());
            var pattern=appeng.api.crafting.PatternDetailsHelper.encodeCraftingPattern(recipe,inputs,result,false,false);
            var decoded=appeng.api.crafting.PatternDetailsHelper.decodePattern(pattern,l);
            h.assertTrue(decoded!=null && decoded.getOutputs().getFirst().amount()==4,"decoded "+key);
            ap.getLogic().getPatternInv().setItemDirect(j++,pattern);
            provider.recipes.add(key);
        }
        ap.getLogic().updatePatterns();
        var ref=new java.util.concurrent.atomic.AtomicReference<java.util.concurrent.Future<appeng.api.networking.crafting.ICraftingPlan>>();
        boolean[] submitted={false};
        h.runAfterDelay(100,()->{
            var grid=ad.getMainNode().getGrid();var crafting=grid.getCraftingService();
            var target=AEItemKey.of(Items.STICK);
            System.out.println("PARITY craftable "+crafting.isCraftable(target)+" CPUs="+crafting.getCpus().size());
            h.assertTrue(crafting.isCraftable(target),"no pattern");
            System.out.println("PARITY oak="+grid.getStorageService().getCachedInventory().get(AEItemKey.of(Items.OAK_LOG))+" planks="+crafting.isCraftable(AEItemKey.of(Items.OAK_PLANKS)));
            var requester=new appeng.api.networking.crafting.ICraftingSimulationRequester(){
                public IActionSource getActionSource(){return SRC;}
                public appeng.api.networking.IGridNode getGridNode(){return ad.getMainNode().getNode();}
            };
            var future=crafting.beginCraftingCalculation(l,requester,target,4,appeng.api.networking.crafting.CalculationStrategy.REPORT_MISSING_ITEMS);
            ref.set(future);
        });
        h.onEachTick(()->{
                var future=ref.get();
                if(future==null || submitted[0])return;
                var crafting=ad.getMainNode().getGrid().getCraftingService();
                if(future==null || !future.isDone() || submitted[0])return;
                submitted[0]=true;
                try{
                    var plan=future.get();
                    h.assertTrue(!plan.simulation(),"missing "+plan.missingItems().keySet());
                    var submission=crafting.submitJob(plan,null,null,false,SRC);
                    h.assertTrue(submission.successful(),"craft error "+submission.errorCode());
                    h.assertTrue(Manufacturing.order(Grid.scan(drive),"minecraft:stick",1).startsWith("Pedido aceito"),"Nexus chain");
                }catch(Exception e){throw new RuntimeException(e);}
        });
        h.runAfterDelay(1000,()->{
            var a=ad.getOriginalCellInventory(0);
            for(var item:List.of(Items.OAK_LOG,Items.OAK_PLANKS,Items.STICK)){
                pair(h,"chain "+BuiltInRegistries.ITEM.getKey(item),a.extract(AEItemKey.of(item),64,SIM,SRC),count(disk,item),item==Items.OAK_LOG?0:item==Items.STICK?4:2);
            }
            for(int y=2;y>=0;y--)for(int x=-1;x<=1;x++)l.removeBlock(q.above(y).east(x),false);
            h.succeed();
        });
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=600)
    public static void speed(GameTestHelper h){
        var l=h.getLevel();var origin=h.absolutePos(new BlockPos(2,2,2));var fake=FakePlayerFactory.getMinecraft(l);
        for(int i=0;i<5;i++){
            int cards=i;
            var p=origin.above(i*10);var q=p.above(5);
            var ctl=nx(l,p,"controller");var drive=nx(l,p.east(),"drive");ctl.power.receiveEnergy(80000,false);
            var d=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
            var send=nx(l,p.above(),"exporter");var receive=nx(l,p.below(),"importer");
            send.face=Direction.UP;receive.face=Direction.DOWN;
            send.filters[0]=new ItemStack(Items.GOLD_INGOT);receive.filters[0]=new ItemStack(Items.IRON_INGOT);
            var ad=(DriveBlockEntity)block(l,q,"ae2:drive");
            block(l,q.east(),"ae2:creative_energy_cell");
            for(var z:List.of(q.above(),q.below())){
                l.removeBlock(z,false);
                PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
            }
            var exp=PartHelper.setPart(l,q.above(),Direction.UP,fake,AEParts.EXPORT_BUS.get());
            var imp=PartHelper.setPart(l,q.below(),Direction.DOWN,fake,AEParts.IMPORT_BUS.get());
            exp.getConfig().setStack(0,new GenericStack(AEItemKey.of(Items.GOLD_INGOT),1));
            imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(Items.IRON_INGOT),1));
            for(int j=0;j<cards;j++){
                send.upgrades[j]=Guide.item("acceleration_card").getDefaultInstance();
                receive.upgrades[j]=Guide.item("acceleration_card").getDefaultInstance();
                imp.getUpgrades().setItemDirect(j,AEItems.SPEED_CARD.stack());
                exp.getUpgrades().setItemDirect(j,AEItems.SPEED_CARD.stack());
            }
            for(var pos:List.of(p,q)){
                block(l,pos.above(2),"minecraft:barrel");
                var barrel=(net.minecraft.world.Container)block(l,pos.below(2),"minecraft:barrel");
                for(int j=0;j<3;j++)barrel.setItem(j,new ItemStack(Items.IRON_INGOT,64));
            }
            var cell=AEItems.ITEM_CELL_1K.stack();
            var s=StorageCells.getCellInventory(cell,null);
            s.insert(AEItemKey.of(Items.GOLD_INGOT),192,DO,SRC);s.persist();
            ad.getInternalInventory().setItemDirect(0,cell);
            for(int j=0;j<3;j++)d.put(Storage.encode(new ItemStack(Items.GOLD_INGOT,64),l));
            long[] first={0,0,0,0};
            h.onEachTick(()->{
                if(h.getTick()>=450)return;
                var a=ad.getOriginalCellInventory(0);if(a==null)return;
                long[] moved={a.extract(AEItemKey.of(Items.IRON_INGOT),192,SIM,SRC),count(d,Items.IRON_INGOT),
                    ((net.minecraft.world.Container)l.getBlockEntity(q.above(2))).countItem(Items.GOLD_INGOT),
                    ((net.minecraft.world.Container)l.getBlockEntity(p.above(2))).countItem(Items.GOLD_INGOT)};
                for(int k=0;k<4;k++)if(first[k]==0 && moved[k]>0)first[k]=moved[k];
            });
            h.runAfterDelay(451,()->{
                System.out.println("PARITY speed cards="+cards+" first="+Arrays.toString(first));
                int amount=new int[]{1,8,32,64,96}[cards];
                pair(h,"import"+cards,first[0],first[1],amount);
                pair(h,"export"+cards,first[2],first[3],amount);
                for(var pos:List.of(p,q)){
                    var a=ad.getOriginalCellInventory(0);
                    var input=(net.minecraft.world.Container)l.getBlockEntity(pos.below(2));
                    var output=(net.minecraft.world.Container)l.getBlockEntity(pos.above(2));
                    long iron=pos.equals(q)?a.extract(AEItemKey.of(Items.IRON_INGOT),192,SIM,SRC):count(d,Items.IRON_INGOT);
                    long gold=pos.equals(q)?a.extract(AEItemKey.of(Items.GOLD_INGOT),192,SIM,SRC):count(d,Items.GOLD_INGOT);
                    System.out.println("PARITY speed450 cards="+cards+(pos.equals(q)?" AE":" Nexus")+" imported="+iron+" exported="+(192-gold));
                    h.assertTrue(input.countItem(Items.IRON_INGOT)+iron==192 && output.countItem(Items.GOLD_INGOT)+gold==192,"speed inventory "+cards);
                }
            });
        }
        h.runAfterDelay(480,()->{
            for(int y=-2;y<=47;y++)for(int x=0;x<=1;x++)l.removeBlock(origin.above(y).east(x),false);
            h.succeed();
        });
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=240)
    public static void aePower(GameTestHelper h){aePowerCheck(h,false);}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=240)
    public static void aeWireless(GameTestHelper h){aePowerCheck(h,true);}
    static void aePowerCheck(GameTestHelper h,boolean wireless){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(1,2,2));
        var battery=(appeng.blockentity.networking.EnergyCellBlockEntity)block(l,p,"ae2:energy_cell");
        var acceptor=(appeng.blockentity.networking.EnergyAcceptorBlockEntity)block(l,p.east(),"ae2:energy_acceptor");
        var target=p.east(2);
        var source=wireless?target.above(2):target;
        var cell=(owmii.powah.block.energycell.EnergyCellTile)block(l,source,"powah:energy_cell_starter");
        var net=wireless?FluxNetworkData.getInstance().createNetwork(FakePlayerFactory.getMinecraft(l),"EnergyTestAE",0x438700,SecurityLevel.PUBLIC,""):null;
        if(wireless){
            ((TileFluxDevice)block(l,source.below(),"fluxnetworks:flux_plug")).connect(net);
            ((TileFluxDevice)block(l,target,"fluxnetworks:flux_point")).connect(net);
        }
        h.runAfterDelay(20,()->{
            cell.getSideConfig().setType(wireless?Direction.DOWN:Direction.WEST,owmii.powah.lib.logistics.Transfer.EXTRACT);
            cell.getEnergy().setStored(10000);
        });
        h.runAfterDelay(90,()->{
            long left=cell.getEnergy().getStored();
            var energy=battery.getMainNode().getGrid().getEnergyService();
            double batteryBefore=battery.getAECurrentPower(),acceptorBefore=acceptor.getAECurrentPower();
            double got=appeng.api.config.PowerUnit.AE.convertTo(appeng.api.config.PowerUnit.FE,battery.getAECurrentPower()+acceptor.getAECurrentPower());
            double available=appeng.api.config.PowerUnit.AE.convertTo(appeng.api.config.PowerUnit.FE,energy.extractAEPower(6000,SIM,appeng.api.config.PowerMultiplier.ONE));
            double removed=appeng.api.config.PowerUnit.AE.convertTo(appeng.api.config.PowerUnit.FE,energy.extractAEPower(6000,DO,appeng.api.config.PowerMultiplier.ONE));
            System.out.println("PARITY AE"+(wireless?"Flux":"Powah")+" input=10000 left="+left+" storedFE="+got+" batteryBeforeAE="+batteryBefore+" acceptorBeforeAE="+acceptorBefore+" simulatedFE="+available+" extractedFE="+removed);
            if(wireless)FluxNetworkData.getInstance().deleteNetwork(net);
            h.assertTrue(left==0 && got>0 && left+got<=10000.001 && available==removed && removed+left==10000,"AE power "+got);
            h.succeed();
        });
    }

    static BlockPos at(BlockPos start,int i){return start.offset(i%4,i/16,(i/4)%4);}
    static String metrics(long[] v){
        Arrays.sort(v);return "us_p50="+v[v.length/2]/1000+" us_p95="+v[v.length*95/100]/1000+" us_max="+v[v.length-1]/1000;
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=300)
    public static void scale(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(0,1,0)).above(10);
        var controllers=new ArrayList<Device>();
        var ids=new ArrayList<UUID>();long total=0;
        for(int j=0;j<8;j++){
            var p=base.above(j*34);
            for(int i=0;i<512;i++){
                var device=nx(l,at(p,i),i==0?"controller":i>=502?"drive":i==501?"exporter":"cable_cat6");
                if(i==0){controllers.add(device);device.power.receiveEnergy(100000,false);device.activeUntil=l.getGameTime()+1000;}
                if(i==501){
                    device.face=Direction.UP;
                    for(int k=0;k<4;k++)device.upgrades[k]=Guide.item("capacity_card").getDefaultInstance();
                    for(int k=0;k<81;k++)device.filters[k]=new ItemStack(Items.DIAMOND);
                }
                if(i>=502)for(int b=0;b<8;b++){
                    var d=Storage.get(l).insert(device,b,Nexus.DISKS.getLast().get().getDefaultInstance());
                    ids.add(d.id);for(int k=0;k<125;k++){
                        var s=new ItemStack(Items.COBBLESTONE);
                        s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("Lot "+j+"."+i+"."+b+"."+k));
                        var entry=Storage.encode(s,l);entry.count=12500;
                        total+=d.put(entry);
                    }
                }
            }
            block(l,at(p,501).above(),"minecraft:barrel");
        }
        h.assertTrue(total==1000000000L,"billion "+total);
        h.runAfterDelay(21,()->{
            long[] scan=new long[96],idle=new long[96],read=new long[96];
            for(int i=-24;i<96;i++){
                var start=controllers.get((i+24)%8);
                long a=System.nanoTime();var g=Grid.scan(start);long b=System.nanoTime();
                var disks=g.disks();long n=0;
                for(var d:disks)n+=d.total();
                long c=System.nanoTime();g.automate(false);long e=System.nanoTime();
                h.assertTrue(g.nodes.size()==512 && g.used==11 && disks.size()==80 && n==125000000L,"large "+g.nodes.size()+"/"+g.used+"/"+disks.size()+"/"+n);
                if(i>=0){scan[i]=b-a;read[i]=c-b;idle[i]=e-c;}
            }
            System.out.println("LOAD 8x512 4000cables 640ssd 80000types 1B scan "+metrics(scan)+" read "+metrics(read)+" idle "+metrics(idle));
            var at=at(base,502);var drive=(Device)l.getBlockEntity(at);
            var other=drive.owner;drive.owner=UUID.randomUUID();
            h.assertTrue(Grid.scan(controllers.getFirst()).disks().size()==72,"ownership invalidation");
            drive.owner=other;
            h.assertTrue(Grid.scan(controllers.getFirst()).disks().size()==80,"owner restore");
            var extra=base.below();nx(l,extra,"cable_cat6");
            h.assertTrue(Grid.scan(controllers.getFirst()).controller==null,"513 limit");l.removeBlock(extra,false);
            h.assertTrue(Grid.scan(controllers.getFirst()).controller!=null,"reconnect");
            var g=Grid.scan(controllers.getFirst());
            var all=g.disks();
            all.getLast().put(Storage.encode(new ItemStack(Items.OAK_LOG,48),l));
            long[] craft=new long[40];
            for(int i=-8;i<40;i++){
                long start=System.nanoTime();
                h.assertTrue(Manufacturing.craft(g,"minecraft:oak_planks"),"big craft");
                if(i>=0)craft[i]=System.nanoTime()-start;
            }
            h.assertTrue(all.stream().mapToLong(d->count(d,Items.OAK_PLANKS)).sum()==192 &&
                all.stream().mapToLong(d->count(d,Items.OAK_LOG)).sum()==0,"large inventory");
            System.out.println("LARGE 80ssd 10k variants single craft "+metrics(craft));
        });
        long[] tick=new long[80];long[] last={0};
        h.onEachTick(()->{
            int t=(int)h.getTick();
            if(t<40 || t>120)return;
            long time=System.nanoTime();if(t>40)tick[t-41]=time-last[0];last[0]=time;
        });
        h.runAfterDelay(125,()->{
            System.out.println("LOAD mixed gametest interval "+metrics(tick));
            var receivers=new ArrayList<net.minecraft.world.Container>();
            var sources=new ArrayList<Storage.Disk>();
            for(int j=0;j<8;j++){
                var port=at(base.above(j*34),501);var bus=(Device)l.getBlockEntity(port);
                receivers.add((net.minecraft.world.Container)l.getBlockEntity(port.above()));
                for(int k=0;k<4;k++)bus.upgrades[k]=Guide.item("acceleration_card").getDefaultInstance();
                var source=Grid.scan(controllers.get(j)).disks().getLast();
                sources.add(source);
                var batch=Storage.encode(new ItemStack(Items.DIAMOND),l);batch.count=96*48;
                h.assertTrue(source.put(batch)==batch.count,"bulk preload");
            }
            long[] full=new long[40];
            for(int r=-8;r<40;r++){
                long a=System.nanoTime();
                for(var c:controllers)Grid.scan(c).automate(false);
                if(r>=0)full[r]=System.nanoTime()-a;
                for(var barrel:receivers){
                    h.assertTrue(barrel.countItem(Items.DIAMOND)==96,"active throughput");
                    barrel.clearContent();
                }
            }
            for(var source:sources)h.assertTrue(count(source,Items.DIAMOND)==0,"bulk residue");
            System.out.println("LARGE 8 networks 768 items/round 48 rounds "+metrics(full));
            for(int j=0;j<8;j++){
                var p=base.above(j*34);l.removeBlock(at(p,501).above(),false);
                for(int i=511;i>=0;i--)l.removeBlock(at(p,i),false);
            }
            ids.forEach(Storage.get(l).disks::remove);h.succeed();
        });
    }
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=16000)
    public static void deepCraft(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));var q=p.above(10);
        var ctrl=nx(l,p,"controller");ctrl.power.receiveEnergy(400000,false);
        var drive=nx(l,p.east(),"drive");
        var rack=nx(l,p.west(),"mini_rack");rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=nx(l,p.above(),"provider");nx(l,p.above(2),"fabricator");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var stock=Map.of(Items.QUARTZ,282,Items.GOLD_INGOT,82,Items.REDSTONE,445,Items.COPPER_INGOT,1,Items.GLASS,36,Items.DIAMOND,3);
        var finalItem=Guide.item("core_256k");
        int[] timing={0,0,0};
        var ad=(DriveBlockEntity)block(l,q,"ae2:drive");
        block(l,q.east(),"ae2:creative_energy_cell");
        block(l,q.west(),"ae2:64k_crafting_storage");
        var ap=(appeng.blockentity.crafting.PatternProviderBlockEntity)block(l,q.above(),"ae2:pattern_provider");
        block(l,q.above(2),"ae2:molecular_assembler");
        var cell=AEItems.ITEM_CELL_1K.stack();
        var base=StorageCells.getCellInventory(cell,null);
        for(var e:stock.entrySet()){
            var a=Storage.encode(e.getKey().getDefaultInstance(),l);a.count=e.getValue();
            h.assertTrue(disk.put(a)==e.getValue() && base.insert(AEItemKey.of(e.getKey()),e.getValue(),DO,SRC)==e.getValue(),"initial counts");
        }
        base.persist();ad.getInternalInventory().setItemDirect(0,cell);
        int j=0;
        for(String key:List.of("nexus:logic","nexus:calculation","nexus:engineering","nexus:alloy","nexus:core_1k","nexus:core_4k","nexus:core_16k","nexus:core_64k","nexus:core_256k")){
            var raw=l.getRecipeManager().byKey(ResourceLocation.parse(key)).orElseThrow();
            var recipe=new net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>(raw.id(),(net.minecraft.world.item.crafting.CraftingRecipe)raw.value());
            ItemStack[] inputs=new ItemStack[9];Arrays.fill(inputs,ItemStack.EMPTY);
            int index=0;
            for(var ing:recipe.value().getIngredients())inputs[index++]=ing.getItems()[0].copyWithCount(1);
            var result=raw.value().getResultItem(l.registryAccess());
            var pattern=appeng.api.crafting.PatternDetailsHelper.encodeCraftingPattern(recipe,inputs,result,false,false);
            var decoded=appeng.api.crafting.PatternDetailsHelper.decodePattern(pattern,l);
            h.assertTrue(decoded!=null && decoded.getOutputs().getFirst().amount()==1,"decoded "+key);
            ap.getLogic().getPatternInv().setItemDirect(j++,pattern);
            provider.recipes.add(key);
        }
        ap.getLogic().updatePatterns();
        var ref=new java.util.concurrent.atomic.AtomicReference<java.util.concurrent.Future<appeng.api.networking.crafting.ICraftingPlan>>();
        boolean[] submitted={false};
        h.runAfterDelay(100,()->{
            long before=disk.total();
            h.assertTrue(!Manufacturing.order(Grid.scan(drive),"nexus:core_256k",2).startsWith("Pedido aceito") &&
                disk.total()==before && rack.recipes.isEmpty(),"large rollback");
            System.out.println("DEEP rejected double order without mutation stock="+before);
            var grid=ad.getMainNode().getGrid();var crafting=grid.getCraftingService();
            var target=AEItemKey.of(finalItem);
            System.out.println("PARITY craftable "+crafting.isCraftable(target)+" CPUs="+crafting.getCpus().size());
            h.assertTrue(crafting.isCraftable(target),"no pattern");

            var requester=new appeng.api.networking.crafting.ICraftingSimulationRequester(){
                public IActionSource getActionSource(){return SRC;}
                public appeng.api.networking.IGridNode getGridNode(){return ad.getMainNode().getNode();}
            };
            var future=crafting.beginCraftingCalculation(l,requester,target,1,appeng.api.networking.crafting.CalculationStrategy.REPORT_MISSING_ITEMS);
            ref.set(future);
        });
        for(int t=105;t<=6400;t+=10)h.runAfterDelay(t,()->{
                if(submitted[0]){
                    if(timing[1]==0 && ad.getOriginalCellInventory(0).extract(AEItemKey.of(finalItem),2,SIM,SRC)>0)timing[1]=(int)h.getTick();
                    if(timing[2]==0 && count(disk,finalItem)>0)timing[2]=(int)h.getTick();
                    return;
                }
                var future=ref.get();
                if(future==null || submitted[0])return;
                var crafting=ad.getMainNode().getGrid().getCraftingService();
                if(future==null || !future.isDone() || submitted[0])return;
                submitted[0]=true;
                try{
                    var plan=future.get();
                    h.assertTrue(!plan.simulation(),"missing "+plan.missingItems().keySet());
                    timing[0]=(int)h.getTick();var submission=crafting.submitJob(plan,null,null,false,SRC);
                    h.assertTrue(submission.successful(),"craft error "+submission.errorCode());
                    h.assertTrue(Manufacturing.order(Grid.scan(drive),"nexus:core_256k",1).startsWith("Pedido aceito"),"Nexus chain");System.out.println("DEEP steps="+rack.recipes.size()+" ae="+plan.patternTimes().values().stream().mapToLong(Long::longValue).sum());
                }catch(Exception e){throw new RuntimeException(e);}
        });
        h.runAfterDelay(6500,()->{
            var a=ad.getOriginalCellInventory(0);
            System.out.println("DEEP ticks="+Arrays.toString(timing)+" pending="+rack.recipes.size()+" remaining="+disk.total()+" ae="+a.getAvailableStacks().keySet());
            h.assertTrue(timing[0]>0 && timing[1]>timing[0] && timing[2]>timing[0] &&
                Math.abs(timing[1]-timing[2])<=20,"Basic must finish within 20 ticks of AE2 on core256");
            pair(h,"core256",a.extract(AEItemKey.of(finalItem),10,SIM,SRC),count(disk,finalItem),1);
            h.assertTrue(a.getAvailableStacks().size()==1 && disk.total()==1 && rack.recipes.isEmpty(),"surplus");
            for(int y=2;y>=0;y--)for(int x=-1;x<=1;x++)l.removeBlock(q.above(y).east(x),false);
            h.succeed();
        });
    }


    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1350)
    public static void sustain(GameTestHelper h){
        var l=h.getLevel();var origin=h.absolutePos(new BlockPos(2,2,2));var fake=FakePlayerFactory.getMinecraft(l);
        for(int i=0;i<5;i++){
            int cards=i;
            var p=origin.above(i*10);var q=p.above(5);
            var ctl=nx(l,p,"controller");var drive=nx(l,p.east(),"drive");ctl.power.receiveEnergy(80000,false);
            var d=Storage.get(l).insert(drive,0,Nexus.DISKS.get(3).get().getDefaultInstance());
            var send=nx(l,p.above(),"exporter");var receive=nx(l,p.below(),"importer");
            send.face=Direction.UP;receive.face=Direction.DOWN;
            send.filters[0]=new ItemStack(Items.GOLD_INGOT);receive.filters[0]=new ItemStack(Items.IRON_INGOT);
            var ad=(DriveBlockEntity)block(l,q,"ae2:drive");
            block(l,q.east(),"ae2:creative_energy_cell");
            for(var z:List.of(q.above(),q.below())){
                l.removeBlock(z,false);
                PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
            }
            var exp=PartHelper.setPart(l,q.above(),Direction.UP,fake,AEParts.EXPORT_BUS.get());
            var imp=PartHelper.setPart(l,q.below(),Direction.DOWN,fake,AEParts.IMPORT_BUS.get());
            exp.getConfig().setStack(0,new GenericStack(AEItemKey.of(Items.GOLD_INGOT),1));
            imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(Items.IRON_INGOT),1));
            for(int j=0;j<cards;j++){
                send.upgrades[j]=Guide.item("acceleration_card").getDefaultInstance();
                receive.upgrades[j]=Guide.item("acceleration_card").getDefaultInstance();
                imp.getUpgrades().setItemDirect(j,AEItems.SPEED_CARD.stack());
                exp.getUpgrades().setItemDirect(j,AEItems.SPEED_CARD.stack());
            }
            for(var pos:List.of(p,q)){
                block(l,pos.above(2),"minecraft:barrel");
                var barrel=(net.minecraft.world.Container)block(l,pos.below(2),"minecraft:barrel");
                for(int j=0;j<3;j++)barrel.setItem(j,new ItemStack(Items.IRON_INGOT,64));
            }
            var cell=AEItems.ITEM_CELL_64K.stack();
            var s=StorageCells.getCellInventory(cell,null);
            s.insert(AEItemKey.of(Items.GOLD_INGOT),180000,DO,SRC);s.persist();
            ad.getInternalInventory().setItemDirect(0,cell);
            var en=Storage.encode(new ItemStack(Items.GOLD_INGOT),l);en.count=180000;d.put(en);

            for(var pos:List.of(p,q)){
                boolean ae=pos.equals(q);long[] tally=new long[4];
                var input=(net.minecraft.world.Container)l.getBlockEntity(pos.below(2));
                var output=(net.minecraft.world.Container)l.getBlockEntity(pos.above(2));
                h.onEachTick(()->{
                    if(h.getTick()>1200)return;
                    int missing=192-input.countItem(Items.IRON_INGOT);
                    tally[0]+=missing;tally[1]+=output.countItem(Items.GOLD_INGOT);
                    if(missing>0)for(int j=0;j<3;j++)input.setItem(j,new ItemStack(Items.IRON_INGOT,64));
                    if(!output.isEmpty())output.clearContent();
                    if(h.getTick()==200){tally[2]=tally[0];tally[3]=tally[1];}
                    if(h.getTick()==1200){
                        var a=ad.getOriginalCellInventory(0);
                        long iron=ae?a.extract(AEItemKey.of(Items.IRON_INGOT),200000,SIM,SRC):count(d,Items.IRON_INGOT);
                        long gold=ae?a.extract(AEItemKey.of(Items.GOLD_INGOT),200000,SIM,SRC):count(d,Items.GOLD_INGOT);
                        System.out.println("SUSTAIN "+cards+(ae?" AE":" NX")+" in="+(iron-tally[2])+" out="+(tally[1]-tally[3]));
                        h.assertTrue(iron==tally[0] && gold+tally[1]==180000 && iron>tally[2] && tally[1]>tally[3],"account "+cards+" "+ae);
                    }
                });
            }
        }
        h.runAfterDelay(1210,()->{
            for(int y=-2;y<=47;y++)for(int x=0;x<=1;x++)l.removeBlock(origin.above(y).east(x),false);
            h.succeed();
        });
    }

    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2800)
    public static void redstoneFeed(GameTestHelper h){feed(h,"mekanism:metallurgic_infuser");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2800)
    public static void steamFeed(GameTestHelper h){feed(h,"modern_industrialization:bronze_furnace");}
    static void feed(GameTestHelper h,String id){
        var l=h.getLevel();var fake=FakePlayerFactory.getMinecraft(l);
        var p=h.absolutePos(new BlockPos(2,2,2));var q=p.above(10);
        boolean mek=id.startsWith("mekanism");
        var in=mek?Items.COPPER_INGOT:Items.RAW_IRON;
        var out=mek?BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:alloy_infused")):Items.IRON_INGOT;
        for(var pos:List.of(p,q)){
            var be=block(l,pos,id);
            if(mek){
                var inf=(mekanism.common.tile.machine.TileEntityMetallurgicInfuser)be;
                for(var type:List.of(mekanism.common.lib.transmitter.TransmissionType.ITEM,mekanism.common.lib.transmitter.TransmissionType.CHEMICAL)){
                    var config=inf.getConfig().getConfig(type);
                    for(var side:mekanism.api.RelativeSide.values()){
                        config.setDataType(type==mekanism.common.lib.transmitter.TransmissionType.ITEM?
                            mekanism.common.tile.component.config.DataType.INPUT_OUTPUT:mekanism.common.tile.component.config.DataType.INPUT,side);
                        inf.getConfig().sideChanged(type,side);
                    }
                }
                inf.getEnergyContainer().setEnergy(inf.getEnergyContainer().getMaxEnergy());
            }
        }
        var ctl=nx(l,p.east(),"controller");var drive=nx(l,p.east(2),"drive");
        ctl.power.receiveEnergy(100000,false);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var send=nx(l,p.above(),"exporter");var receive=nx(l,p.below(),"importer");
        send.face=Direction.DOWN;receive.face=Direction.UP;
        for(var z:List.of(p.above(),p.below()))nx(l,z.east(),"cable_cat5");
        send.filters[0]=new ItemStack(in);receive.filters[0]=new ItemStack(out);
        disk.put(Storage.encode(new ItemStack(in,8),l));disk.put(Storage.encode(new ItemStack(Items.DIAMOND,2),l));
        var ad=(DriveBlockEntity)block(l,q.east(),"ae2:drive");
        block(l,q.east(2),"ae2:creative_energy_cell");
        for(var z:List.of(q.above(),q.below(),q.above().east(),q.below().east())){
            l.removeBlock(z,false);
            PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
        }
        var exp=PartHelper.setPart(l,q.above(),Direction.DOWN,fake,AEParts.EXPORT_BUS.get());
        var imp=PartHelper.setPart(l,q.below(),Direction.UP,fake,AEParts.IMPORT_BUS.get());
        exp.getConfig().setStack(0,new GenericStack(AEItemKey.of(in),1));
        imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(out),1));
        var cell=AEItems.ITEM_CELL_1K.stack();
        var storage=StorageCells.getCellInventory(cell,null);
        storage.insert(AEItemKey.of(in),8,DO,SRC);storage.insert(AEItemKey.of(Items.DIAMOND),2,DO,SRC);storage.persist();
        ad.getInternalInventory().setItemDirect(0,cell);

        var supply=nx(l,p.north(),"exporter");supply.face=Direction.SOUTH;nx(l,p.north().east(),"cable_cat5");
        String key=mek?"mekanism:redstone":"modern_industrialization:steam";
        var resource=ResourceLocation.parse(key);
        supply.upgrades[mek?5:4]=Guide.item(mek?"chemical_card":"fluid_card").getDefaultInstance();
        h.assertTrue(ResourceBus.ghost(supply,0,mek?2:1,key),"filter");
        if(!mek){
            for(var z:List.of(q.west(),q.west().above())){
                l.removeBlock(z,false);
                PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
            }
            ad.getInternalInventory().setItemDirect(1,AEItems.FLUID_CELL_1K.stack());
            var feed=PartHelper.setPart(l,q.west(),Direction.EAST,fake,AEParts.EXPORT_BUS.get());
            feed.getUpgrades().setItemDirect(0,AEItems.SPEED_CARD.stack());
            feed.getConfig().setStack(0,new GenericStack(AEFluidKey.of(BuiltInRegistries.FLUID.get(resource)),1));
        }
        h.runAfterDelay(120,()->{
            var a=ad.getOriginalCellInventory(0);
            pair(h,key+" starved",a.extract(AEItemKey.of(out),99,SIM,SRC),count(disk,out),0);
            if(mek){
                drive.bays[1]=Infusion.icon(resource,80);
                var port=l.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(),q,Direction.WEST);
                h.assertTrue(port.insertChemical(new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(resource),80),mekanism.api.Action.EXECUTE).isEmpty(),"chemical");
            }else{
                var steam=BuiltInRegistries.FLUID.get(resource);
                drive.bays[1]=Reservoir.ssd(false).getDefaultInstance();
                int amt=Reservoir.fluid(drive.bays[1]).fill(new net.neoforged.neoforge.fluids.FluidStack(steam,16000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                var fs=ad.getMainNode().getGrid().getStorageService().getInventory();
                h.assertTrue(amt==16000 && fs.insert(AEFluidKey.of(steam),amt,DO,SRC)==amt,"steam preload");
            }
            drive.setChanged();
        });
        if(mek)for(int t=150;t<=2400;t+=150)h.runAfterDelay(t,()->{
            for(var pos:List.of(p,q)){
                var inf=(mekanism.common.tile.machine.TileEntityMetallurgicInfuser)l.getBlockEntity(pos);
                inf.getEnergyContainer().setEnergy(inf.getEnergyContainer().getMaxEnergy());
            }
        });
        h.runAfterDelay(2550,()->{
            var a=ad.getOriginalCellInventory(0);
            if(!mek)System.out.println("FLOW steam AE remaining="+ad.getOriginalCellInventory(1).extract(AEFluidKey.of(BuiltInRegistries.FLUID.get(resource)),16000,SIM,SRC)+" NX="+Reservoir.fluid(drive.bays[1]).getFluidInTank(0).getAmount());
            pair(h,key+" products",a.extract(AEItemKey.of(out),99,SIM,SRC),count(disk,out),8);
            pair(h,key+" inputs",a.extract(AEItemKey.of(in),99,SIM,SRC),count(disk,in),0);
            pair(h,key+" control",a.extract(AEItemKey.of(Items.DIAMOND),99,SIM,SRC),count(disk,Items.DIAMOND),2);
            if(mek)h.assertTrue(Infusion.available(Grid.scan(drive),resource)==0,"residue");
            else{
                long ae=ad.getOriginalCellInventory(1).extract(AEFluidKey.of(BuiltInRegistries.FLUID.get(resource)),16000,SIM,SRC);
                long nx=Reservoir.fluid(drive.bays[1]).getFluidInTank(0).getAmount();
                ae+=l.getCapability(Capabilities.FluidHandler.BLOCK,q,Direction.WEST).getFluidInTank(0).getAmount();
                nx+=l.getCapability(Capabilities.FluidHandler.BLOCK,p,Direction.WEST).getFluidInTank(0).getAmount();
                System.out.println("FLOW steam consumption AE="+(16000-ae)+" NX="+(16000-nx));
                h.assertTrue(ae==nx && ae<16000,"steam balance");
            }
            for(int y=9;y<=11;y++)for(int x=-1;x<=2;x++)for(int z=0;z<=1;z++)l.removeBlock(p.above(y).east(x).north(z),false);
            h.succeed();
        });
    }

    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=930)
    public static void splitWater(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var sep=(mekanism.common.tile.machine.TileEntityElectrolyticSeparator)block(l,p,"mekanism:electrolytic_separator");
        var fluid=mekanism.common.lib.transmitter.TransmissionType.FLUID;
        var chem=mekanism.common.lib.transmitter.TransmissionType.CHEMICAL;
        for(var side:mekanism.api.RelativeSide.values()){
            sep.getConfig().getConfig(fluid).setDataType(mekanism.common.tile.component.config.DataType.INPUT,side);
            sep.getConfig().getConfig(chem).setDataType(side==mekanism.api.RelativeSide.BOTTOM?
                mekanism.common.tile.component.config.DataType.OUTPUT_1:mekanism.common.tile.component.config.DataType.OUTPUT_2,side);
            sep.getConfig().sideChanged(fluid,side);sep.getConfig().sideChanged(chem,side);
        }
        var ctrl=nx(l,p.east(),"controller");var drive=nx(l,p.east(2),"drive");ctrl.power.receiveEnergy(100000,false);
        for(var z:List.of(p.above(),p.below(),p.north()))nx(l,z.east(),"cable_cat5");
        var water=nx(l,p.above(),"exporter");water.face=Direction.DOWN;
        var left=nx(l,p.below(),"importer");left.face=Direction.UP;
        var right=nx(l,p.north(),"importer");right.face=Direction.SOUTH;
        water.upgrades[4]=Guide.item("fluid_card").getDefaultInstance();
        for(var bus:List.of(left,right))bus.upgrades[5]=Guide.item("chemical_card").getDefaultInstance();
        h.assertTrue(ResourceBus.ghost(water,0,1,"minecraft:water") && ResourceBus.ghost(left,0,2,"mekanism:hydrogen")
            && ResourceBus.ghost(right,0,2,"mekanism:oxygen"),"filters");
        drive.bays[0]=Reservoir.ssd(false).getDefaultInstance();
        for(int i=1;i<=2;i++)drive.bays[i]=Reservoir.ssd(true).getDefaultInstance();
        var tank=Reservoir.fluid(drive.bays[0]);
        tank.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        for(int t=1;t<840;t+=5)h.runAfterDelay(t,()->sep.getEnergyContainer().setEnergy(sep.getEnergyContainer().getMaxEnergy()));
        h.runAfterDelay(870,()->{
            long hydrogen=Infusion.available(Grid.scan(drive),ResourceLocation.parse("mekanism:hydrogen"));
            long oxygen=Infusion.available(Grid.scan(drive),ResourceLocation.parse("mekanism:oxygen"));
            System.out.println("FLOW separator water="+tank.getFluidInTank(0).getAmount()+" machine="+sep.fluidTank.getFluidAmount()+"/"+sep.leftTank.getStored()+"/"+sep.rightTank.getStored()+" H="+hydrogen+" O="+oxygen);
            h.assertTrue(hydrogen==1000 && oxygen==500 && tank.getFluidInTank(0).isEmpty() && sep.fluidTank.isEmpty() && sep.leftTank.isEmpty() && sep.rightTank.isEmpty(),"gas balance");
            h.succeed();
        });
    }

    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=80)
    public static void resourceRates(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var ctrl=nx(l,p,"controller");var drive=nx(l,p.east(),"drive");
        var exp=nx(l,p.above(),"exporter");var imp=nx(l,p.below(),"importer");
        ctrl.activeUntil=l.getGameTime()+20;var g=Grid.scan(drive);
        var hydrogen=ResourceLocation.parse("mekanism:hydrogen");
        drive.bays[0]=Reservoir.ssd(false).getDefaultInstance();drive.bays[1]=Infusion.icon(hydrogen,64000);
        var water=Reservoir.fluid(drive.bays[0]);
        var external=new net.neoforged.neoforge.fluids.capability.templates.FluidTank(64000);
        var gas=new ChemicalCell(Reservoir.ssd(true).getDefaultInstance());
        water.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,64000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        for(var bus:List.of(exp,imp)){
            bus.upgrades[4]=Guide.item("fluid_card").getDefaultInstance();bus.upgrades[5]=Guide.item("chemical_card").getDefaultInstance();
            ResourceBus.ghost(bus,0,1,"minecraft:water");ResourceBus.ghost(bus,1,2,hydrogen.toString());
        }
        for(int i=0;i<=4;i++){
            if(i>0)for(var bus:List.of(exp,imp))bus.upgrades[i-1]=Guide.item("acceleration_card").getDefaultInstance();
            int expected=1000<<i;
            for(int j=0;j<32;j++){
                h.assertTrue(ResourceBus.moveFluid(g,exp,0,external) && ChemicalBus.transfer(g,exp,1,gas),"out");
                h.assertTrue(external.getFluidAmount()==expected && gas.getChemicalInTank(0).getAmount()==expected,"limit "+i);
                h.assertTrue(ResourceBus.moveFluid(g,imp,0,external) && ChemicalBus.transfer(g,imp,1,gas),"in");
                h.assertTrue(external.isEmpty() && gas.getChemicalInTank(0).isEmpty() && water.getFluidInTank(0).getAmount()==64000 && Infusion.available(g,hydrogen)==64000,"accounting");
            }
            System.out.println("FLOW cards="+i+" water and H each direction per call="+expected+" cycles=32");
        }
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external0(GameTestHelper h){external(h,"create:item_vault");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external1(GameTestHelper h){external(h,"functionalstorage:oak_4");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external2(GameTestHelper h){external(h,"sophisticatedstorage:diamond_barrel");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external3(GameTestHelper h){external(h,"extended_industrialization:large_configurable_chest");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external4(GameTestHelper h){external(h,"nuclearsq:future_chest_sqc");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external5(GameTestHelper h){external(h,"gtceu:bronze_crate");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external6(GameTestHelper h){external(h,"productivebees:centrifuge");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external7(GameTestHelper h){external(h,"industrialforegoing:resourceful_furnace");}
    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=2700)
    public static void external8(GameTestHelper h){external(h,"mysticalagriculture:furnace");}
    static void external(GameTestHelper h,String id){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));var q=p.above(8);
        String mod=id.split(":")[0];
        if(!net.neoforged.fml.ModList.get().isLoaded(mod)){System.out.println("SKIP "+id);h.succeed();return;}
        var fake=FakePlayerFactory.getMinecraft(l);
        boolean machine=id.endsWith("furnace") || id.endsWith("centrifuge");
        var item=id.endsWith("centrifuge")?Items.HONEYCOMB:Items.RAW_IRON;
        int n=machine?3:37;
        for(var pos:List.of(p,q))block(l,pos,id);
        var ctl=nx(l,p.east(),"controller");var drive=nx(l,p.east(2),"drive");ctl.power.receiveEnergy(100000,false);
        var d=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var send=nx(l,p.above(),"exporter");send.face=Direction.DOWN;nx(l,p.above().east(),"cable_cat5");
        var ad=(DriveBlockEntity)block(l,q.east(),"ae2:drive");block(l,q.east(2),"ae2:creative_energy_cell");
        for(var z:List.of(q.above(),q.above().east())){
            l.removeBlock(z,false);PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
        }
        var exp=PartHelper.setPart(l,q.above(),Direction.DOWN,fake,AEParts.EXPORT_BUS.get());
        var cell=AEItems.ITEM_CELL_1K.stack();var a=StorageCells.getCellInventory(cell,null);
        a.insert(AEItemKey.of(item),n,DO,SRC);a.persist();ad.getInternalInventory().setItemDirect(0,cell);
        d.put(Storage.encode(new ItemStack(item,n),l));send.filters[0]=new ItemStack(item);
        exp.getConfig().setStack(0,new GenericStack(AEItemKey.of(item),1));
        h.runAfterDelay(50,()->{
            var info=new StringBuilder();
            for(var face:Direction.values()){
                var cap=l.getCapability(Capabilities.ItemHandler.BLOCK,p,face);
                if(cap==null)continue;
                info.append(face).append("=").append(cap.getSlots()).append("/");
                for(int i=0;i<cap.getSlots();i++)if(!cap.getStackInSlot(i).isEmpty())info.append(cap.getStackInSlot(i));
            }
            System.out.println("PORT "+id+" "+info);
        });
        h.runAfterDelay(700,()->{
            long ae=n-ad.getOriginalCellInventory(0).extract(AEItemKey.of(item),999,SIM,SRC),nx=n-count(d,item);
            System.out.println("EXT "+id+" sent AE="+ae+" NX="+nx);
            pair(h,id,ae,nx,n);
            for(var pos:List.of(p,q)){
                var cap=l.getCapability(Capabilities.ItemHandler.BLOCK,pos,Direction.UP);
                int got=0;for(int i=0;i<cap.getSlots();i++)if(cap.getStackInSlot(i).is(item))got+=cap.getStackInSlot(i).getCount();
                h.assertTrue(id.endsWith("centrifuge") || got==n,id+" stored "+got);
            }
            if(machine){
                if(id.startsWith("mystical"))for(var pos:List.of(p,q)){
                    var fuel=l.getCapability(Capabilities.ItemHandler.BLOCK,pos,Direction.WEST);
                    h.assertTrue(net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(fuel,new ItemStack(Items.COAL),false).isEmpty(),"coal");
                }
                var product=id.endsWith("centrifuge")?BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivebees:wax")):Items.IRON_INGOT;
                var rx=nx(l,p.below(),"importer");rx.face=Direction.UP;rx.filters[0]=new ItemStack(product);
                nx(l,p.below().east(),"cable_cat5");
                for(var z:List.of(q.below(),q.below().east())){
                    l.removeBlock(z,false);
                    PartHelper.setPart(l,z,null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
                }
                var imp=PartHelper.setPart(l,q.below(),Direction.UP,fake,AEParts.IMPORT_BUS.get());
                imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(product),1));
            }else{
                l.removeBlock(p.above(),false);l.removeBlock(q.above(),false);
                var rx=nx(l,p.above(),"importer");rx.face=Direction.DOWN;rx.filters[0]=new ItemStack(item);
                PartHelper.setPart(l,q.above(),null,fake,AEParts.GLASS_CABLE.item(appeng.api.util.AEColor.TRANSPARENT));
                var imp=PartHelper.setPart(l,q.above(),Direction.DOWN,fake,AEParts.IMPORT_BUS.get());
                imp.getConfig().setStack(0,new GenericStack(AEItemKey.of(item),1));
            }
        });
        if(id.startsWith("industrial"))for(int t=710;t<2350;t+=10)h.runAfterDelay(t,()->{
            for(var pos:List.of(p,q)){
                var fe=l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,Direction.WEST);
                if(fe!=null)fe.receiveEnergy(100000,false);
            }
        });
        h.runAfterDelay(2400,()->{
            if(machine){
                var product=id.endsWith("centrifuge")?BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivebees:wax")):Items.IRON_INGOT;
                pair(h,id+" processed",ad.getOriginalCellInventory(0).extract(AEItemKey.of(product),999,SIM,SRC),count(d,product),3);
                if(id.endsWith("centrifuge"))for(var pos:List.of(p,q)){
                    var honey=l.getCapability(Capabilities.FluidHandler.BLOCK,pos,Direction.WEST);
                    h.assertTrue(honey!=null && honey.getFluidInTank(0).getAmount()==300 &&
                        BuiltInRegistries.FLUID.getKey(honey.getFluidInTank(0).getFluid()).getPath().contains("honey"),"honey");
                    System.out.println("FLOW honey "+honey.getFluidInTank(0).getAmount());
                }
            }else{
                pair(h,id+" return",ad.getOriginalCellInventory(0).extract(AEItemKey.of(item),999,SIM,SRC),count(d,item),n);
                for(var pos:List.of(p,q)){
                    var cap=l.getCapability(Capabilities.ItemHandler.BLOCK,pos,Direction.UP);
                    for(int i=0;i<cap.getSlots();i++)h.assertTrue(cap.getStackInSlot(i).isEmpty(),id+" residue");
                }
            }
            for(int y=-1;y<=1;y++)for(int x=0;x<=2;x++)l.removeBlock(q.above(y).east(x),false);
            h.succeed();
        });
    }

    @GameTest(templateNamespace="minecraft",template=HOUSE,timeoutTicks=1300)
    public static void fluidOrder(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var ctrl=nx(l,p,"controller");ctrl.power.receiveEnergy(250000,false);ctrl.activeUntil=l.getGameTime()+15;
        var drive=nx(l,p.east(),"drive");var rack=nx(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=nx(l,p.above(),"provider");var at=p.above(2);
        block(l,at,"modern_industrialization:bronze_furnace");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var steam=ResourceLocation.parse("modern_industrialization:steam");
        var in=new ItemStack(Items.RAW_IRON);var out=new ItemStack(Items.IRON_INGOT);
        var id=MachinePattern.encode(new ItemStack[]{in},out,null,0,steam,400,new ItemStack[0]);
        provider.recipes.add(id);
        disk.put(Storage.encode(in.copyWithCount(2),l));
        drive.bays[1]=ProcessFluid.icon(steam,350);
        drive.bays[2]=ProcessFluid.icon(steam,449);
        var g=Grid.scan(rack);
        h.assertTrue(Manufacturing.order(g,id,2).contains("Faltam 1 mB") && rack.recipes.isEmpty() &&
            disk.total()==2 && ProcessFluid.available(g,steam)==799,"fluid rollback");
        drive.bays[2]=ProcessFluid.icon(steam,450);
        h.assertTrue(Manufacturing.order(g,id,2).startsWith("Pedido aceito"),"fluid submit");
        h.runAfterDelay(980,()->{
            long left=ProcessFluid.available(Grid.scan(drive),steam);
            var tank=l.getCapability(Capabilities.FluidHandler.BLOCK,at,Direction.DOWN);
            System.out.println("COMPLEX MI steam remaining="+left+" machine="+tank.getFluidInTank(0).getAmount()+" ingots="+count(disk,Items.IRON_INGOT)+" waiting="+rack.recipes.size());
            h.assertTrue(left==0 && tank.getFluidInTank(0).isEmpty() && rack.recipes.isEmpty() &&
                count(disk,Items.IRON_INGOT)==2 && disk.total()==2,"steam order");
            h.succeed();
        });
    }
}
