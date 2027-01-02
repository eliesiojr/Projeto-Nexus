package dev.nexusstorage;

import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

@GameTestHolder("nexus")
@PrefixGameTestTemplate(false)
public final class NexusTests {
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void partialClaims(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var rack=place(l,p,"server_rack");
        var front=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();
        var extra=place(l,p.above(),"mini_rack");installModule(extra,"compute_basic");
        place(l,p.relative(right),"compute_shelf");
        var drive=place(l,p.below(),"storage_shelf");place(l,p.below().relative(right),"drive");
        place(l,p.below().relative(front.getOpposite()),"heat_sink");populate(rack,2);
        var provider=place(l,p.relative(front.getOpposite()),"provider");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var iron=new ItemStack(Items.IRON_INGOT,4);
        var water=net.minecraft.resources.ResourceLocation.parse("minecraft:water");
        var gas=Reservoir.mek()?net.minecraft.resources.ResourceLocation.parse("mekanism:hydrogen"):null;
        var id=MachinePattern.encode(new ItemStack[]{iron},new ItemStack(Items.COMPARATOR),gas,gas==null?0:40,water,250,new ItemStack[0]);
        provider.recipes.add(id);disk.put(Storage.encode(iron.copyWithCount(6),l));
        ServerRack.service(rack);var g=Grid.scan(rack);
        rack.recipes.add(id);rack.furnace=p.east();rack.partSent=1;rack.fluidSent=100;rack.delivered=gas==null?0:20;
        var nbt=rack.saveWithoutMetadata(l.registryAccess());rack.resetDispatch();rack.loadWithComponents(nbt,l.registryAccess());
        ServerRack.service(rack);g=Grid.scan(rack);
        drive.bays[1]=ProcessFluid.icon(water,400);
        if(gas!=null)drive.bays[2]=Infusion.icon(gas,60);
        h.assertTrue(!Manufacturing.order(g,id,1).startsWith("Pedido aceito") && extra.recipes.isEmpty(),"one iron short");
        disk.put(Storage.encode(iron.copyWithCount(1),l));
        drive.bays[1]=ProcessFluid.icon(water,399);
        h.assertTrue(Manufacturing.order(g,id,1).contains("Faltam 1 mB") && extra.recipes.isEmpty(),"one mB water short");
        drive.bays[1]=ProcessFluid.icon(water,400);
        if(gas!=null){
            drive.bays[2]=Infusion.icon(gas,59);
            h.assertTrue(Manufacturing.order(g,id,1).contains("Faltam 1 mB") && extra.recipes.isEmpty(),"one mB hydrogen short");
            drive.bays[2]=Infusion.icon(gas,60);
        }
        h.assertTrue(Manufacturing.order(g,id,1).startsWith("Pedido aceito") && extra.recipes.size()==1,"reserve remaining only");
        h.assertTrue(ProcessFluid.available(g,water)==400 && (gas==null || Infusion.available(g,gas)==60) && disk.total()==7,"no premature debit");
        System.out.println("CLAIMS_PASS partial reload, 7 iron, 400 water, hydrogen="+(gas!=null));h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void concurrentQueue(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var rack=place(l,p,"server_rack");
        var front=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();
        var extra=place(l,p.above(),"mini_rack");installModule(extra,"compute_basic");
        place(l,p.relative(right),"compute_shelf");
        var drive=place(l,p.below(),"storage_shelf");place(l,p.below().relative(right),"drive");
        place(l,p.below().relative(front.getOpposite()),"heat_sink");populate(rack,2);
        var provider=place(l,p.relative(front.getOpposite()),"provider");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        provider.recipes.addAll(java.util.List.of("minecraft:oak_planks","minecraft:stick"));
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG),l));
        ServerRack.service(rack);var g=Grid.scan(rack);
        h.assertTrue(Manufacturing.order(g,"minecraft:stick",2).startsWith("Pedido aceito") && rack.recipes.size()==3,"one log to eight sticks");
        var removed=Storage.get(l).eject(drive,0);
        h.assertTrue(g.disks().isEmpty()&&disk.total()==1&&!rack.recipes.isEmpty(),"remove disk during order");
        h.assertTrue(Storage.get(l).insert(drive,0,removed)==disk,"restore disk to live queue");
        rack.paused=true;
        h.assertTrue(!Manufacturing.order(g,"minecraft:oak_planks",1).startsWith("Pedido aceito") && extra.recipes.isEmpty(),"duplicate log claim");
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG),l));
        h.assertTrue(Manufacturing.order(g,"minecraft:oak_planks",1).startsWith("Pedido aceito") && extra.recipes.size()==1,"independent stock");
        h.assertTrue(disk.total()==2,"planning did not withdraw stock");
        Manufacturing.cancel(rack);
        h.assertTrue(Manufacturing.order(g,"minecraft:stick",2).startsWith("Pedido aceito"),"release on cancel");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void cabinetOrientation(GameTestHelper h){
        var level=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(8);
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        for(var front:Direction.Plane.HORIZONTAL){
            var right=switch(front){
                case NORTH->Direction.WEST;case WEST->Direction.SOUTH;
                case SOUTH->Direction.EAST;case EAST->Direction.NORTH;
                default->throw new AssertionError();
            };
            var q=p.relative(right);
            level.setBlockAndUpdate(p,Nexus.DEVICES.get("server_rack").get().defaultBlockState().setValue(facing,front));
            level.setBlockAndUpdate(q,Nexus.DEVICES.get("storage_shelf").get().defaultBlockState().setValue(facing,front));
            var head=(Device)level.getBlockEntity(p);var part=(Device)level.getBlockEntity(q);
            Cabinet.refresh(level,p);
            h.assertTrue(head.getBlockState().getValue(Cabinet.CORNER)==1 && part.getBlockState().getValue(Cabinet.FRAME)==4,"facing "+front);
            for(int depth=1;depth<=2;depth++){
                for(var pos:java.util.List.of(p.below(depth),q.below(depth)))
                    level.setBlockAndUpdate(pos,Nexus.DEVICES.get("drive").get().defaultBlockState().setValue(facing,front));
                Cabinet.refresh(level,p);
                var rear=front.getOpposite();
                var ports=Cabinet.thermalPorts(head);
                h.assertTrue(ports.size()==2&&ports.stream().allMatch(n->n.getBlockState().getValue(Cabinet.THERMAL_PORT)&&Cabinet.thermalHead(n,rear)==head),"paired ports "+front+" height "+(depth+1));
                h.assertTrue(!part.getBlockState().getValue(Cabinet.THERMAL_PORT),"no top row thermal port");
                var link=(Device)level.getBlockEntity(p.below(depth));
                var fe=(Device)level.getBlockEntity(q.below(depth));
                var outward=depth==1?Direction.DOWN:rear;
                for(var face:Direction.values()){
                    for(var data:java.util.List.of(head,part)){
                        h.assertTrue((Cabinet.networkHead(data,face)==head)==(face==Direction.UP||face==rear),"DATA face "+front+" "+face);
                        h.assertTrue(level.getCapability(Capabilities.EnergyStorage.BLOCK,data.getBlockPos(),face)==null,"DATA cannot accept FE");
                    }
                    h.assertTrue((Cabinet.networkHead(link,face)==head)==(face==outward)&&Cabinet.networkHead(fe,face)==null,"LINK and FE faces "+front+" "+face);
                    h.assertTrue((level.getCapability(Capabilities.EnergyStorage.BLOCK,fe.getBlockPos(),face)!=null)==(face==outward)
                        &&level.getCapability(Capabilities.EnergyStorage.BLOCK,link.getBlockPos(),face)==null,"only FE accepts energy");
                }
                h.assertTrue(head.getBlockState().getValue(Cabinet.NET_PORT)==Cabinet.DATA&&part.getBlockState().getValue(Cabinet.NET_PORT)==Cabinet.DATA
                    &&link.getBlockState().getValue(Cabinet.NET_PORT)==(depth==1?Cabinet.LINK_DOWN:Cabinet.LINK_REAR)
                    &&fe.getBlockState().getValue(Cabinet.NET_PORT)==(depth==1?Cabinet.FE_DOWN:Cabinet.FE_REAR),"port model agrees with routing");
                if(depth==2){
                    h.assertTrue(!link.getBlockState().getValue(Cabinet.THERMAL_PORT),"no bottom row thermal port");
                    h.assertTrue(level.getCapability(Capabilities.EnergyStorage.BLOCK,q.below(),Direction.DOWN)==null
                        &&Cabinet.networkHead(ports.getFirst(),Direction.DOWN)==null,"tall expansion retires compact sockets");
                }
            }
            var energy=BlockCapabilityCache.create(Capabilities.EnergyStorage.BLOCK,level,q.below(2),front.getOpposite());
            var active=energy.getCapability();
            h.assertTrue(active!=null&&active.receiveEnergy(20,false)==20,"physical FE transfers to the rack");
            level.removeBlock(q.below(),false);
            h.assertTrue(Cabinet.thermalPorts(head).isEmpty()&&!((Device)level.getBlockEntity(p.below())).getBlockState().getValue(Cabinet.THERMAL_PORT),"broken cabinet closes sockets");
            h.assertTrue(energy.getCapability()==null&&!active.canReceive()&&active.receiveEnergy(20,false)==0
                &&head.getBlockState().getValue(Cabinet.NET_PORT)==0,"assembly loss invalidates cached FE and the port model");
            for(int depth=1;depth<=2;depth++)for(var pos:java.util.List.of(p.below(depth),q.below(depth)))level.removeBlock(pos,false);
            level.removeBlock(q,false);
            h.assertTrue(head.getBlockState().getValue(Cabinet.CORNER)==0,"trim restored "+front);
            level.removeBlock(p,false);
        }
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void cabinetCluster(GameTestHelper h){
        var level=h.getLevel();var c=h.absolutePos(new BlockPos(2,2,2)).above(15);
        var hub=place(level,c,"link_hub");
        var shelves=new java.util.ArrayList<Device>();
        for(var dir:Direction.Plane.HORIZONTAL){
            var p=c.relative(dir,3).above(2);
            for(int i=1;i<3;i++)place(level,c.relative(dir,i),"cable_fiber");
            var rack=place(level,p,"server_rack",dir);populateRear(rack,2);
            installModule(rack,"cpu_2");
            var right=dir.getCounterClockWise();
            for(int i=1;i<6;i++){
                var d=place(level,p.below(i/2).relative(right,i%2),"storage_shelf",dir);shelves.add(d);
                if(i==1)installModule(d,"ram_2");
                else for(int j=0;j<8;j++)Storage.get(level).insert(d,j,Nexus.DISKS.getFirst().get().getDefaultInstance());
            }
            place(level,p.below().relative(dir.getOpposite()),"heat_sink");ServerRack.service(rack);
            checkLinkAndFe(h,rack,c.relative(dir,2),right);
        }
        var g=Grid.scan(hub);
        h.assertTrue(g.capacity==256 && g.used==20 && g.disks().size()==128,"four 2x3 cabinets "+g.error+" "+g.used);
        var shelf=shelves.getLast();var pos=shelf.getBlockPos();var saved=new ItemStack[8];
        var front=shelf.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        for(int i=0;i<8;i++)saved[i]=g.store.eject(shelf,i);
        level.removeBlock(pos.relative(front.getOpposite()),false);
        level.removeBlock(pos,false);
        h.assertTrue(Grid.scan(hub).disks().size()==96 && Grid.scan(hub).capacity==192,"one incomplete cabinet offline");
        var replacement=place(level,pos,"storage_shelf",front);
        for(int i=0;i<8;i++)g.store.insert(replacement,i,saved[i]);
        h.assertTrue(Grid.scan(replacement).disks().size()==128,"restore 128");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void mixedCabinet(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(8);
        var rack=place(l,p,"server_rack");
        var front=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();var rear=front.getOpposite();
        var side=p.relative(right);
        var top=place(l,side,"compute_shelf");var middle=place(l,p.below(),"storage_shelf");
        var blade=place(l,side.below(),"compute_shelf");
        var low=place(l,p.below(2),"storage_shelf");var last=place(l,side.below(2),"storage_shelf");
        populate(rack,2);
        place(l,p.below().relative(rear),"heat_sink");
        for(var part:java.util.List.of(middle,low,last))for(int i=0;i<8;i++)
            Storage.get(l).insert(part,i,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var provider=place(l,p.relative(rear),"provider");
        place(l,provider.getBlockPos().above(),"fabricator");
        place(l,provider.getBlockPos().relative(right.getOpposite()),"fabricator");
        ServerRack.service(rack);
        var g=Grid.scan(last);
        h.assertTrue(g.online(rack) && g.disks().size()==24 && g.active.containsAll(java.util.List.of(top,blade)),"mixed 24 SSDs: "+g.error+" "+g.used);
        h.assertTrue(ServerRack.steps(rack)==512 && ServerRack.lanes(rack)==2,"RAM/CPU limits");
        h.assertTrue(Cabinet.mask(rack)==3 && Cabinet.mask(blade)==14 && Cabinet.mask(last)==12,"frame joins");
        var disk=g.disks().getFirst();
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG,4),l));
        String id="minecraft:oak_planks";provider.recipes.add(id);
        h.assertTrue(Manufacturing.order(g,id,4).startsWith("Pedido aceito") && rack.recipes.size()==4,"modular order");
        h.assertTrue(!Manufacturing.order(g,id,1).startsWith("Pedido aceito")&&top.recipes.isEmpty()&&blade.recipes.isEmpty(),"only the root accepts new orders");
        long wait=10-l.getGameTime()%10;
        h.runAfterDelay(wait+1,()->{
            h.assertTrue(rack.recipes.size()==2,"two physical fabricators, remaining "+rack.recipes.size());
            h.assertTrue(rack.getBlockState().getValue(Cabinet.CORNER)==3 && last.getBlockState().getValue(Cabinet.FRAME)==12,"connected models");
        });
        h.runAfterDelay(wait+11,()->{
            var net=Grid.scan(rack);
            h.assertTrue(rack.recipes.isEmpty() && net.disks().stream().mapToLong(d->d.total()).sum()==16,"4 logs to 16 planks");
            l.removeBlock(blade.getBlockPos(),false);
            h.assertTrue(Cabinet.mask(last)==4 && !Grid.scan(rack).online(rack),"incomplete rack offline");
            var legacy=place(l,side.below(),"compute_shelf");
            legacy.recipes.add(id);
            var registries=l.registryAccess();
            var saved=legacy.saveWithoutMetadata(registries);legacy.recipes.clear();
            legacy.loadWithComponents(saved,registries);
            installModule(legacy,"gpu_2");ServerRack.service(rack);
            h.assertTrue(Grid.scan(rack).disks().size()==24,"all SSDs back after repairing frame");
            var extra=place(l,side.relative(right),"storage_shelf");
            h.assertTrue(Cabinet.head(extra)==null,"width limit");
            disk.put(Storage.encode(new ItemStack(Items.OAK_LOG),l));
            h.runAfterDelay(10,()->{
                h.assertTrue(legacy.recipes.isEmpty()&&!legacy.readyForCraft()
                    &&Grid.scan(rack).disks().stream().mapToLong(d->d.total()).sum()==20,"saved legacy queue completes but cannot take new orders");
                h.succeed();
            });
        });
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void sharedTerminal27(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(16);
        var a=FakePlayerFactory.get(l,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"OperatorA"));
        var b=FakePlayerFactory.get(l,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"OperatorB"));
        var terminal=place(l,p,"terminal");var drive=place(l,p.east(2),"drive");
        var ctrl=place(l,p.east(),"controller");ctrl.activeUntil=l.getGameTime()+30;
        terminal.owner=drive.owner=ctrl.owner=a.getUUID();
        terminal.terminalUsers.add(b.getUUID());a.setPos(p.getCenter());b.setPos(p.getCenter());
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        disk.put(Storage.encode(Items.EMERALD.getDefaultInstance(),l));
        var first=new TerminalMenu(31,a.getInventory(),terminal,false);
        var second=new TerminalMenu(32,b.getInventory(),terminal,false);
        a.containerMenu=first;b.containerMenu=second;
        var stale=new TerminalAction(32,second.val(TerminalMenu.REV),"take",0,"");
        first.act(new TerminalAction(31,first.val(TerminalMenu.REV),"take",0,""));
        second.act(stale);
        h.assertTrue(first.getCarried().is(Items.EMERALD)&&second.getCarried().isEmpty()&&disk.total()==0,"two readers one withdrawal");
        terminal.terminalUsers.clear();h.assertTrue(!second.stillValid(b),"revoke live menu");
        a.containerMenu=a.inventoryMenu;b.containerMenu=b.inventoryMenu;
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void subnet27(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var a=place(l,p,"controller");var b=place(l,p.north(3),"controller");
        a.activeUntil=b.activeUntil=l.getGameTime()+10;
        var send=place(l,p.north(),"stock_interface");var receive=place(l,p.north(2),"stock_interface");
        l.setBlockAndUpdate(receive.getBlockPos(),receive.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        var first=place(l,p.east(),"drive");var second=place(l,p.north(3).east(),"drive");
        var src=Storage.get(l).insert(first,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var dst=Storage.get(l).insert(second,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        send.sample=receive.sample=Items.EMERALD.getDefaultInstance();send.threshold=16;receive.threshold=4;
        src.put(Storage.encode(send.sample.copyWithCount(20),l));
        var one=Grid.scan(a);var two=Grid.scan(b);
        h.assertTrue(one.controller!=two.controller&&one.used==2&&two.used==2,"separate channel budgets");
        one.automate();two.automate();
        h.assertTrue(src.total()==4&&dst.total()==16,"paired targets");
        long begin=System.nanoTime();
        for(int k=0;k<43200;k++){
            send.threshold=(k&1)==0?4:16;receive.threshold=20-send.threshold;
            one.automate();two.automate();
            if(src.total()!=receive.threshold||dst.total()!=send.threshold)h.fail("subnet balance "+k);
        }
        System.out.println("SUBNET_PASS 43200 accelerated pairs, conserved 20, ms="+(System.nanoTime()-begin)/1000000);
        var detached=Storage.get(l).eject(second,0);var cloned=detached.copy();
        h.assertTrue(Storage.get(l).insert(second,0,detached)==dst && Storage.get(l).insert(first,1,cloned)==null,"duplicate rejection");
        var snap=Storage.get(l).save(new CompoundTag(),l.registryAccess());
        for(var raw:snap.getList("disks",net.minecraft.nbt.Tag.TAG_COMPOUND)){
            var tag=(CompoundTag)raw;
            if(tag.getUUID("id").equals(dst.id)){
                var example=tag.getList("entries",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0).getCompound("item");
                example.putString("id","absent_test:missing_item");
            }
        }
        var loaded=Storage.load(snap,l.registryAccess());
        var unknown=loaded.disks.get(dst.id).entries.getFirst();
        h.assertTrue(unknown.sample.isEmpty()&&unknown.count==16&&unknown.raw.getString("id").equals("absent_test:missing_item"),"missing mod retained");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void subnetGuards(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var a=place(l,p,"controller");var b=place(l,p.north(3),"controller");
        a.activeUntil=b.activeUntil=l.getGameTime()+100;
        var send=place(l,p.north(),"stock_interface");var receive=place(l,p.north(2),"stock_interface",Direction.SOUTH);
        var first=place(l,p.east(),"drive");var second=place(l,p.north(3).east(),"drive");
        var src=Storage.get(l).insert(first,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var dst=Storage.get(l).insert(second,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        send.sample=Items.EMERALD.getDefaultInstance();
        send.sample.set(DataComponents.CUSTOM_NAME,Component.literal("Rede A"));
        receive.sample=send.sample.copy();send.threshold=16;receive.threshold=4;
        src.put(Storage.encode(send.sample.copyWithCount(20),l));
        receive.owner=UUID.randomUUID();Grid.invalidate();
        h.assertTrue(!Automation.bridge(Grid.scan(a),send,receive)&&src.total()==20&&dst.total()==0,"different owner blocks bridge");
        receive.owner=send.owner;Grid.invalidate();
        receive.sample.set(DataComponents.CUSTOM_NAME,Component.literal("Rede B"));
        h.assertTrue(!Automation.bridge(Grid.scan(a),send,receive)&&src.total()==20&&dst.total()==0,"different components block bridge");
        receive.sample=send.sample.copy();receive.requireSignal=true;
        h.assertTrue(!l.hasNeighborSignal(receive.getBlockPos())&&!Automation.bridge(Grid.scan(a),send,receive)
            &&src.total()==20&&dst.total()==0,"receiver redstone gate");
        receive.requireSignal=false;send.requireSignal=true;
        Grid.scan(a).automate();
        h.assertTrue(!l.hasNeighborSignal(send.getBlockPos())&&src.total()==20&&dst.total()==0,"sender redstone gate");
        send.requireSignal=false;b.activeUntil=l.getGameTime()-1;
        h.assertTrue(!Automation.bridge(Grid.scan(a),send,receive)&&src.total()==20&&dst.total()==0,"offline receiver");
        b.activeUntil=l.getGameTime()+100;
        h.assertTrue(Automation.bridge(Grid.scan(a),send,receive)&&src.total()==4&&dst.total()==16
            &&dst.find(send.sample).count==16,"reconnect conserves exact variant");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void reservoirCompartments(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var c=place(l,p,"controller");c.activeUntil=l.getGameTime()+100;
        var drive=place(l,p.east(),"drive");
        h.assertTrue(Reservoir.install(drive,0,Reservoir.ssd(false).getDefaultInstance())
            &&Reservoir.install(drive,1,Reservoir.ssd(false).getDefaultInstance()),"two fluid SSDs");
        var g=Grid.scan(c);var ports=Reservoir.ports(g,"");
        h.assertTrue(ports.size()==2&&ports.getFirst().index()==0&&ports.getLast().index()==1,"separate bay ports");
        var empty=Reservoir.exchange(ports.getFirst(),Items.WATER_BUCKET.getDefaultInstance(),false);
        h.assertTrue(empty.is(Items.BUCKET)&&ports.getLast().valid()
            &&Reservoir.exchange(ports.getLast(),Items.LAVA_BUCKET.getDefaultInstance(),false).is(Items.BUCKET),"fill independently");
        ports=Reservoir.ports(g,"");
        h.assertTrue(Reservoir.exchange(ports.getFirst(),empty,true).is(Items.WATER_BUCKET)
            &&Reservoir.fluid(drive.bays[0]).getFluidInTank(0).isEmpty()
            &&Reservoir.fluid(drive.bays[1]).getFluidInTank(0).getFluid()==net.minecraft.world.level.material.Fluids.LAVA,
            "withdraw selected bay only");
        var stale=Reservoir.ports(g,"").getLast();
        // Chunk unload invalidates a block entity without physically ejecting its bays.
        drive.setRemoved();
        h.assertTrue(!stale.valid()&&Reservoir.exchange(stale,Items.BUCKET.getDefaultInstance(),true).isEmpty()
            &&Reservoir.fluid(stale.original()).getFluidInTank(0).getAmount()==1000,"removed drive cannot exchange");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void rearPort(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(11);
        var part=place(l,p,"provider_face");part.face=Direction.SOUTH;
        var control=place(l,p.west(2),"controller");control.activeUntil=l.getGameTime()+10;
        place(l,p.west(),"cable_cat5");
        h.assertTrue(!Grid.scan(control).online(part),"lateral connection forbidden");
        place(l,p.west().north(),"cable_cat5");place(l,p.north(),"cable_cat5");
        h.assertTrue(Grid.scan(control).online(part),"rear data");
        for(var dir:Direction.values()){
            var s=part.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,dir);
            for(var side:Direction.values())h.assertTrue(Cable.accepts(s,side)==(dir==side.getOpposite()),"one socket");
        }
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void automation27(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var c=place(l,p,"controller");c.activeUntil=l.getGameTime()+100;
        var drive=place(l,p.east(),"drive");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var iface=place(l,p.north(),"stock_interface");
        var out=p.north(2);
        l.setBlockAndUpdate(out,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var emitter=place(l,p.west(),"level_emitter");
        var sample=Items.DIAMOND.getDefaultInstance();
        emitter.sample=sample;emitter.threshold=3;iface.sample=sample;iface.threshold=4;
        disk.partition=Storage.encode(sample,l).raw;
        h.assertTrue(disk.put(Storage.encode(Items.IRON_INGOT.getDefaultInstance(),l))==0,"partition");
        disk.put(Storage.encode(sample.copyWithCount(8),l));
        var grid=Grid.scan(c);grid.automate();grid.automate();
        h.assertTrue(disk.total()==4 && grid.handler(iface).getStackInSlot(0).getCount()==4,"stock capped");
        h.assertTrue(emitter.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED),"level high");
        iface.requireSignal=true;iface.threshold=8;emitter.threshold=12;
        l.removeBlock(emitter.getBlockPos(),false);grid=Grid.scan(c);grid.automate();
        h.assertTrue(disk.total()==4,"requires redstone");
        var data=Storage.get(l);var saved=Storage.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
        h.assertTrue(saved.disks.get(disk.id).partition.equals(disk.partition),"persist partition");
        var terminal=place(l,p.above(),"terminal");var guest=UUID.randomUUID();
        h.assertTrue(!terminal.canOpen(guest),"private");
        terminal.terminalUsers.add(guest);
        var copy=new Device(p.above(),terminal.getBlockState());
        copy.loadWithComponents(terminal.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        h.assertTrue(copy.canOpen(guest)&&!copy.canOpen(UUID.randomUUID()),"permission persistence");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void partitionPriority(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var c=place(l,p,"controller");c.activeUntil=l.getGameTime()+100;
        var high=place(l,p.east(),"drive");var low=place(l,p.west(),"drive");
        high.priority=9;low.priority=-9;Grid.invalidate();
        var data=Storage.get(l);
        var a=data.insert(high,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var b=data.insert(low,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var first=Items.DIAMOND_SWORD.getDefaultInstance();
        first.set(DataComponents.CUSTOM_NAME,Component.literal("Partição A"));
        var second=first.copy();second.set(DataComponents.CUSTOM_NAME,Component.literal("Partição B"));
        b.put(Storage.encode(first,l));
        var grid=Grid.scan(c);
        h.assertTrue(grid.disks().size()==2&&grid.disks().getFirst()==a,"priority order");
        h.assertTrue(Grid.add(grid.disks(),first,l,true)==1&&a.total()==0&&b.total()==1,"simulation has no debit");
        var forks=grid.disks().stream().map(Storage.Disk::fork).toList();
        h.assertTrue(Grid.add(forks,first,l,false)==1&&forks.getFirst().total()==1&&forks.getLast().total()==1
            &&a.total()==0&&b.total()==1,"forks preserve priority and originals");
        h.assertTrue(grid.deposit(first)==1&&a.total()==1&&b.total()==1,"higher priority before existing");
        high.priority=-9;low.priority=9;Grid.invalidate();grid=Grid.scan(c);
        h.assertTrue(grid.deposit(first)==1&&a.total()==1&&b.total()==2,"priority swap");
        high.priority=low.priority=0;Grid.invalidate();grid=Grid.scan(c);
        var ordered=grid.disks();
        var partitioned=ordered.getFirst();var unrestricted=ordered.getLast();
        unrestricted.put(Storage.encode(second,l));
        h.assertTrue(grid.deposit(second)==1&&partitioned.find(second)==null
            &&unrestricted.find(second).count==2,"existing variant breaks a priority tie");
        var partDrive=partitioned==a?high:low;var openDrive=partDrive==high?low:high;
        partitioned.partition=Storage.encode(first,l).raw;
        partDrive.priority=-9;openDrive.priority=9;Grid.invalidate();grid=Grid.scan(c);
        long before=partitioned.total();
        h.assertTrue(grid.deposit(first)==1&&partitioned.total()==before+1,"exact partition before unrestricted priority");
        partDrive.priority=9;openDrive.priority=-9;Grid.invalidate();grid=Grid.scan(c);
        h.assertTrue(Grid.add(java.util.List.of(partitioned),second,l,true)==0
            &&Grid.add(java.util.List.of(partitioned),second,l,false)==0,"differing components blocked even in simulation");
        h.assertTrue(grid.deposit(second)==1&&partitioned.total()==before+1
            &&unrestricted.find(second).count==3,"other named variant routed without loss");
        var saved=Storage.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
        var loaded=saved.disks.get(partitioned.id);
        h.assertTrue(loaded.partition.equals(partitioned.partition)&&loaded.find(first).count==before+1
            &&loaded.find(second)==null,"persist component partition");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void emitterDisconnect(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(13);
        var c=place(l,p,"controller");c.activeUntil=l.getGameTime()+100;
        var drive=place(l,p.east(),"drive");
        var emitter=place(l,p.west(),"level_emitter");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        emitter.sample=Items.DIAMOND.getDefaultInstance();emitter.threshold=1;
        disk.put(Storage.encode(emitter.sample,l));
        Grid.scan(c).automate();
        var powered=net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
        h.assertTrue(l.getBlockState(emitter.getBlockPos()).getValue(powered),"emitter begins high");
        l.removeBlock(c.getBlockPos(),false);
        h.runAfterDelay(12,()->{
            h.assertTrue(!l.getBlockState(emitter.getBlockPos()).getValue(powered),"disconnected emitter fails safe");
            h.succeed();
        });
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void materials27(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(15);
        var press=place(l,p,"circuit_press");var user=FakePlayerFactory.getMinecraft(l);
        var logic=Guide.item("logic").getDefaultInstance();
        h.assertTrue(!Progression.press(press,user,logic)&&logic.getCount()==1,"preserve underpowered");
        press.power.receiveEnergy(20000,false);
        h.assertTrue(Progression.press(press,user,logic)&&logic.isEmpty()&&press.power.getEnergyStored()==16000,"board");
        h.assertTrue(Progression.press(press,user,Guide.item("resonant_shard").getDefaultInstance())&&press.power.getEnergyStored()==0,"chip");
        var matrix=(Progression.Matrix)net.minecraft.world.level.block.Block.byItem(Guide.item("resonant_matrix"));
        var pos=p.above(3);
        l.setBlockAndUpdate(pos,matrix.defaultBlockState());
        var rng=net.minecraft.util.RandomSource.create(12);
        for(int i=0;i<512;i++)matrix.randomTick(matrix.defaultBlockState(),l,pos,rng);
        for(var side:Direction.values())h.assertTrue(l.getBlockState(pos.relative(side)).getBlock().asItem()==Guide.item("resonant_crystal"),"regrowth");
        h.assertTrue(l.getBlockState(pos).getDestroySpeed(l,pos)<0,"matrix protected");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void energyDemand(GameTestHelper h){
        var src=new net.neoforged.neoforge.energy.EnergyStorage(10000,10000,10000,10000);
        var dest=new net.neoforged.neoforge.energy.EnergyStorage(2000);
        h.assertTrue(FaceEnergy.transfer(src,dest,3200)==2000 && src.getEnergyStored()==8000,"demand only");
        h.assertTrue(FaceEnergy.transfer(src,dest,3200)==0 && src.getEnergyStored()==8000,"full destination");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void unifiedCabinet(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(16);
        var root=place(l,p,"drive");
        var right=root.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        h.assertTrue(Cabinet.head(root)==null && Cabinet.accessible(root),"standalone");
        var ctrl=place(l,p.relative(right.getOpposite()),"controller");ctrl.activeUntil=l.getGameTime()+20;
        for(int i=0;i<6;i++){
            var d=i==0?root:place(l,p.below(i/2).relative(right,i%2),"drive");
            for(int k=0;k<8;k++)Storage.get(l).insert(d,k,Nexus.DISKS.getFirst().get().getDefaultInstance());
            if(i==3||i==5){
                Cabinet.refresh(l,p);
                h.assertTrue(Cabinet.mask(root)==3 && Cabinet.head(d)==root && Grid.scan(root).disks().size()==8*(i+1),"joined "+i);
            }
        }
        var rack=place(l,p.above(6),"server_rack");populateRear(rack,1);installModule(rack,"cpu_1");
        place(l,p.above(5).south(),"heat_sink");
        ServerRack.service(rack);h.assertTrue(!rack.running,"standalone server rejected");
        completeRack(rack);populate(rack,1);ServerRack.service(rack);h.assertTrue(rack.running,"complete server");
        l.removeBlock(p.above(5).relative(right),false);ServerRack.service(rack);
        h.assertTrue(!rack.running,"incomplete server rejected");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void storageCabinet(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(8);
        var root=place(l,p,"storage_rack");
        var right=root.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        var ctrl=place(l,p.relative(right.getOpposite()),"controller");ctrl.activeUntil=l.getGameTime()+20;
        for(int i=0;i<6;i++){
            var d=i==0?root:place(l,p.below(i/2).relative(right,i%2),"storage_shelf");
            for(int j=0;j<8;j++)Storage.get(l).insert(d,j,Nexus.DISKS.getFirst().get().getDefaultInstance());
        }
        var g=Grid.scan(root);
        h.assertTrue(g.used==6 && g.disks().size()==48,"48 SSDs, six channels");
        var extra=place(l,p.below(3),"storage_shelf");
        h.assertTrue(Cabinet.head(extra)==null,"height limit");
        var rightLow=(Device)l.getBlockEntity(p.below(2).relative(right));
        var open=net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
        Cabinet.toggle(rightLow);
        h.assertTrue(root.getBlockState().getValue(open)&&rightLow.getBlockState().getValue(open)&&!extra.getBlockState().getValue(open),"shared door");
        Cabinet.toggle(root);
        h.assertTrue(!rightLow.getBlockState().getValue(open),"closed door");
        var ssd=Storage.get(l).eject(rightLow,7);
        var packet=rightLow.getUpdateTag(l.registryAccess());
        h.assertTrue(rightLow.visibleBays==127 && packet.getByte("occupied")==127 && !packet.contains("bay0"),"empty slot, private contents");
        Storage.get(l).insert(rightLow,7,ssd);
        h.assertTrue(rightLow.visibleBays==255,"filled slots");
        var owner=rightLow.owner;rightLow.owner=UUID.randomUUID();
        h.assertTrue(Grid.scan(root).disks().size()==40,"isolate different owner");
        rightLow.owner=owner;Grid.invalidate();
        h.assertTrue(Grid.scan(root).disks().size()==48,"restore bays");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void partialDispatch(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var control=place(l,p,"controller");control.activeUntil=l.getGameTime()+40;
        var drive=place(l,p.east(),"drive");var rack=place(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=place(l,p.above(),"provider");var at=p.above(2);
        l.setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var target=(net.minecraft.world.Container)l.getBlockEntity(at);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var input=new ItemStack(Items.IRON_INGOT,4);
        disk.put(Storage.encode(input,l));
        var id=MachinePattern.encode(new ItemStack[]{input},new ItemStack(Items.COMPARATOR));
        var task=MachinePattern.decode(id);provider.recipes.add(id);var g=Grid.scan(rack);
        for(int i=1;i<target.getContainerSize();i++)target.setItem(i,new ItemStack(Items.STONE,64));
        target.setItem(0,input.copyWithCount(63));
        task.step(g,rack,id);
        h.assertTrue(target.getItem(0).getCount()==64 && disk.total()==3 && rack.partSent==1,"partial input 1/4");
        var tag=rack.saveWithoutMetadata(l.registryAccess());
        rack.resetDispatch();rack.loadWithComponents(tag,l.registryAccess());
        task.step(g,rack,id);
        h.assertTrue(rack.partSent==1 && disk.total()==3 && at.equals(rack.furnace),"blocked after reload");
        target.setItem(1,ItemStack.EMPTY);task.step(g,rack,id);
        h.assertTrue(target.getItem(1).getCount()==3 && rack.sent==1 && disk.total()==0,"only remainder");
        target.clearContent();target.setItem(0,new ItemStack(Items.COMPARATOR));
        h.assertTrue(task.step(g,rack,id) && disk.total()==1 && rack.furnace==null,"finished once");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void alternativePatterns(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var control=place(l,p,"controller");control.activeUntil=l.getGameTime()+40;
        var drive=place(l,p.east(),"drive");var rack=place(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=place(l,p.above(),"provider");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var iron=new ItemStack(Items.IRON_INGOT);var part=new ItemStack(Items.COMPARATOR);
        disk.put(Storage.encode(iron,l));
        var nested=MachinePattern.encode(new ItemStack[]{iron},new ItemStack(Items.STICK));
        var missing=MachinePattern.encode(new ItemStack[]{new ItemStack(Items.STICK),new ItemStack(Items.DIAMOND)},part);
        var valid=MachinePattern.encode(new ItemStack[]{iron},part);
        var result=MachinePattern.encode(new ItemStack[]{part},new ItemStack(Items.REPEATER));
        provider.recipes.addAll(java.util.List.of(nested,missing,valid,result));
        var g=Grid.scan(rack);
        h.assertTrue(!Manufacturing.order(g,missing,1).startsWith("Pedido aceito") && rack.recipes.isEmpty(),"respect explicit choice");
        h.assertTrue(Manufacturing.order(g,result,1).startsWith("Pedido aceito"),"fallback after nested missing input");
        h.assertTrue(rack.recipes.equals(java.util.List.of(valid,result)) && disk.total()==1,"discard failed branch");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void multiProcess(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        var control=place(l,p,"controller");control.activeUntil=l.getGameTime()+40;
        var drive=place(l,p.east(),"drive");var rack=place(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var provider=place(l,p.above(),"provider");var at=p.above(2);
        l.setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var machine=(net.minecraft.world.Container)l.getBlockEntity(at);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var second=Storage.get(l).insert(drive,1,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var a=new ItemStack(Items.IRON_INGOT);var b=new ItemStack(Items.REDSTONE);
        disk.put(Storage.encode(a,l));second.put(Storage.encode(a,l));disk.put(Storage.encode(b,l));
        var result=new ItemStack(Items.COMPARATOR,2);
        var extras=new ItemStack[]{new ItemStack(Items.GOLD_NUGGET),new ItemStack(Items.QUARTZ)};
        var parts=new ItemStack[]{a.copyWithCount(2),b};
        var id=MachinePattern.encode(parts,result,null,0,null,0,extras);
        var task=MachinePattern.decode(id);var g=Grid.scan(rack);
        h.assertTrue(task!=null && task.parts.size()==2 && task.outputs.size()==3,"codec");
        h.assertTrue(MachinePattern.decode("!minecraft:stick*4!minecraft:oak_planks")!=null,"legacy pattern");
        h.assertTrue(MachinePattern.decode(id+"!+minecraft:quartz*1")==null && MachinePattern.decode(id+"!~minecraft:water*0")==null,"invalid pattern");
        provider.recipes.add(id);
        h.assertTrue(Manufacturing.order(g,id,1).startsWith("Pedido aceito"),"plan split disks");
        machine.setItem(2,extras[0].copy());
        h.assertTrue(!task.step(g,rack,id) && rack.furnace==null,"occupied side product");
        machine.clearContent();
        for(int i=0;i<3;i++)h.assertTrue(!task.step(g,rack,id),"early completion");
        h.assertTrue(machine.countItem(Items.IRON_INGOT)==2 && machine.countItem(Items.REDSTONE)==1 && disk.total()+second.total()==0,"dispatch");
        // Controlled test double: change the contents as a third-party processor would.
        machine.clearContent();machine.setItem(0,result.copyWithCount(1));
        h.assertTrue(!task.step(g,rack,id) && rack.partReceived==1,"partial primary");
        var nbt=rack.saveWithoutMetadata(l.registryAccess());
        rack.resetDispatch();rack.loadWithComponents(nbt,l.registryAccess());
        h.assertTrue(rack.sent==2 && rack.partReceived==1 && at.equals(rack.furnace),"recover partial");
        machine.setItem(0,result.copyWithCount(1));machine.setItem(1,extras[1].copy());
        h.assertTrue(!task.step(g,rack,id) && !task.step(g,rack,id) && rack.collected==1,"wait byproduct");
        machine.setItem(2,extras[0].copy());
        h.assertTrue(!task.step(g,rack,id) && task.step(g,rack,id),"completion");
        h.assertTrue(machine.isEmpty() && disk.find(result).count==2 && disk.find(extras[0]).count==1 &&
            disk.find(extras[1]).count==1 && rack.furnace==null && rack.collected==0,"accounting");
        rack.recipes.clear();
        System.out.println("COMPLEX 2 item inputs across SSDs, 3 physical outputs, partial extraction and NBT resume passed");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void portSaturation(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(8);
        var rackPos=p.south(2);
        var rack=place(l,rackPos,"server_rack",Direction.SOUTH);completeRack(rack);populate(rack,6);
        var coolingPos=rackPos.north().below();
        var cold=place(l,coolingPos,"chiller");charge(cold,ThermalFluids.MIX,1000);
        place(l,coolingPos.west(),"pump");place(l,coolingPos.west().below(),"radiator");place(l,coolingPos.below(),"coolant_pipe");
        ServerRack.service(rack);
        var sw=place(l,p.south(),"data_switch");
        l.setBlockAndUpdate(sw.getBlockPos(),sw.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
        var first=place(l,p,"cable_quantum");place(l,p.above(),"cable_quantum");
        for(int i=2;i<=131;i++){
            place(l,p.above(i),"cable_quantum");
            for(var face:Direction.Plane.HORIZONTAL)place(l,p.above(i).relative(face),"drive");
        }
        long begin=System.nanoTime();var g=Grid.scan(rack);long elapsed=System.nanoTime()-begin;
        h.assertTrue(g.capacity==2048 && g.used==515 && g.loads.get(sw)==512 && g.loads.get(first)==512,"512 shared "+g.reason(sw));
        h.assertTrue(g.active.stream().filter(d->d.is("drive")).count()==515,"unrouted drives");
        rack.rear[0]=Guide.item("nic_3").getDefaultInstance();ServerRack.sync(rack);ServerRack.service(rack);
        g=Grid.scan(rack);
        h.assertTrue(g.capacity==256 && g.used==67,"NIC limitation "+g.reason(sw));
        var second=place(l,rackPos.above(),"drive");
        h.assertTrue(Grid.scan(second).used==68 && Grid.scan(second).online(second),"another DATA port");
        for(int i=131;i>=2;i--){
            for(var face:Direction.Plane.HORIZONTAL)l.removeBlock(p.above(i).relative(face),false);
            l.removeBlock(p.above(i),false);
        }
        for(int y=0;y<=2;y++)for(int x=0;x<=1;x++)l.removeBlock(rackPos.below(y).east(x),false);
        for(var pos:java.util.List.of(rackPos.above(),coolingPos,coolingPos.west(),coolingPos.below(),coolingPos.west().below()))l.removeBlock(pos,false);
        l.removeBlock(p.above(),false);l.removeBlock(p,false);l.removeBlock(p.south(),false);
        System.out.println("INFRA 520 physical drives, 512 active, NIC swap 64+1, cold scan us="+elapsed/1000);
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void autocraftMemoryBoundary(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,3,2)).above(8);
        var front=Direction.NORTH;
        var rear=front.getOpposite();
        var rack=place(level,pos,"server_rack",front);
        completeRack(rack);
        populateRear(rack,1);
        installModule(rack,"cpu_1");
        var ram=ServerRack.neighbor(rack,front.getCounterClockWise());
        installModule(ram,"ram_1");
        var tray=ServerRack.neighbor(rack,Direction.DOWN);
        var disk=Storage.get(level).insert(tray,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        place(level,tray.getBlockPos().relative(rear),"heat_sink");
        var provider=place(level,pos.relative(rear),"provider");
        String hopper="minecraft:hopper";
        provider.recipes.addAll(java.util.List.of(hopper,"minecraft:chest","minecraft:oak_planks","minecraft:iron_ingot_from_nuggets"));
        var iron=Items.IRON_INGOT.getDefaultInstance();
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG,128),level));
        disk.put(Storage.encode(iron.copyWithCount(320),level));
        ServerRack.service(rack);
        var grid=Grid.scan(rack);
        h.assertTrue(grid.online(provider) && grid.disks().contains(disk),"online planner fixture");

        h.assertTrue(Manufacturing.order(grid,hopper,64).startsWith("Pedido aceito") && rack.recipes.size()==256,
            "RAM I accepts exactly 256 steps");
        Manufacturing.cancel(rack);
        h.assertTrue(disk.total()==448,"planning and cancellation leave the ingredients in storage");
        disk.take(disk.find(iron),1);
        disk.put(Storage.encode(new ItemStack(Items.IRON_NUGGET,9),level));
        h.assertTrue(Manufacturing.order(grid,hopper,64).contains("servidor excedido") && rack.recipes.isEmpty(),
            "RAM I rejects the 257th step");

        installModule(ram,"ram_2");
        h.assertTrue(Manufacturing.order(Grid.scan(rack),hopper,64).startsWith("Pedido aceito") && rack.recipes.size()==257,
            "RAM II accepts the same 257-step plan");
        h.assertTrue(disk.find(iron).count==319 && disk.total()==456,"neither plan withdrew ingredients");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void autocraftGpuLanes(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,3,2)).above(8);
        var front=Direction.NORTH;
        var rear=front.getOpposite();
        var right=front.getCounterClockWise();
        var rack=place(level,pos,"server_rack",front);
        completeRack(rack);
        var tray=place(level,pos.below(2),"storage_shelf",front);
        place(level,tray.getBlockPos().relative(right),"storage_shelf",front);
        populateRear(rack,6);
        installModule(rack,"cpu_6");
        var otherTop=ServerRack.neighbor(rack,right);
        installModule(otherTop,"ram_1");
        var gpu=ServerRack.neighbor(otherTop,Direction.DOWN);
        installModule(gpu,"gpu_5");
        h.assertTrue(ServerRack.lanes(rack)==6,"CPU VI and GPU V have six lanes");
        installModule(gpu,"gpu_6");
        h.assertTrue(ServerRack.lanes(rack)==6,"CPU VI still limits GPU VI to six lanes");

        installModule(ServerRack.neighbor(rack,Direction.DOWN),"cpu_1");
        h.assertTrue(ServerRack.lanes(rack)==7,"adding CPU I opens the seventh GPU VI lane");
        installModule(gpu,"gpu_5");
        int drawV=ServerRack.draw(rack);
        h.assertTrue(ServerRack.lanes(rack)==6,"GPU V remains limited with two CPUs");
        installModule(gpu,"gpu_6");
        h.assertTrue(ServerRack.draw(rack)==drawV+128,"GPU VI adds 128 FE/t");

        var sticks=place(level,pos.relative(rear),"provider");
        var planks=place(level,otherTop.getBlockPos().relative(rear),"provider");
        sticks.recipes.add("minecraft:stick");
        planks.recipes.add("minecraft:oak_planks");
        var fabs=new java.util.ArrayList<Device>();
        for(var face:java.util.List.of(Direction.UP,Direction.DOWN,rear,right.getOpposite()))
            fabs.add(place(level,sticks.getBlockPos().relative(face),"fabricator"));
        for(var face:java.util.List.of(Direction.UP,rear,right))
            fabs.add(place(level,planks.getBlockPos().relative(face),"fabricator"));
        place(level,gpu.getBlockPos().relative(rear),"heat_sink");
        var disk=Storage.get(level).insert(tray,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG,4),level));
        ServerRack.service(rack);
        int initialEnergy=rack.power.getEnergyStored();
        var grid=Grid.scan(rack);
        h.assertTrue(grid.online(sticks) && grid.online(planks) && grid.active.containsAll(fabs),"seven online Fabricators");
        h.assertTrue(Manufacturing.order(grid,"minecraft:stick",7).startsWith("Pedido aceito") && rack.recipes.size()==11,
            "seven stick crafts with four plank crafts");

        long wait=10-level.getGameTime()%10;
        h.runAfterDelay(wait+1,()->{
            h.assertTrue(rack.recipes.size()==4 && sticks.dispatched==4 && planks.dispatched==3,
                "seven stages in one ten-tick window across two providers");
            h.assertTrue(initialEnergy-rack.power.getEnergyStored()==10*ServerRack.draw(rack),"one FE billing window");
        });
        h.runAfterDelay(wait+11,()->{
            h.assertTrue(rack.recipes.isEmpty() && disk.find(Items.OAK_LOG.getDefaultInstance())==null
                && disk.find(Items.OAK_PLANKS.getDefaultInstance()).count==2
                && disk.find(Items.STICK.getDefaultInstance()).count==28,"four logs yield 28 sticks and two planks");
            h.succeed();
        });
    }

    private static Device place(net.minecraft.server.level.ServerLevel l,BlockPos p,String kind){
        l.setBlockAndUpdate(p,Nexus.DEVICES.get(kind).get().defaultBlockState());
        return (Device)l.getBlockEntity(p);
    }
    private static Device place(net.minecraft.server.level.ServerLevel l,BlockPos p,String kind,Direction front){
        var state=Nexus.DEVICES.get(kind).get().defaultBlockState();
        l.setBlockAndUpdate(p,state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,front));
        return (Device)l.getBlockEntity(p);
    }
    private static void checkLinkAndFe(GameTestHelper h,Device rack,BlockPos linkPos,Direction right){
        var l=h.getLevel();
        var fe=place(l,linkPos.relative(right),"cable_copper");installModule(fe,"energy_card_1");
        var link=(Device)l.getBlockEntity(linkPos);installModule(link,"energy_card_1");
        h.assertTrue(link.energy.discover(false)==null,"LINK cable cannot bridge to adjacent FE cable");
        int before=rack.power.getEnergyStored();
        h.assertTrue(fe.energy.receiveEnergy(100,false)==100&&rack.power.getEnergyStored()==before+100,"FE cable powers rack alongside LINK");
    }
    private static void charge(Device d,ThermalFluids.Liquid f,int amount){
        int got=d.thermal.fill(new net.neoforged.neoforge.fluids.FluidStack(f.source.get(),amount),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        if(got!=amount)throw new AssertionError("fill "+got);
    }
    private static void completeRack(Device rack){
        var l=rack.server();var p=rack.getBlockPos();
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        var face=rack.getBlockState().getValue(facing);
        for(int i=1;i<=3;i++){
            var pos=p.below(i/2).relative(face.getCounterClockWise(),i%2);
            l.setBlockAndUpdate(pos,Nexus.DEVICES.get("drive").get().defaultBlockState().setValue(facing,face));
            ((Device)l.getBlockEntity(pos)).owner=rack.owner;
        }
        Cabinet.refresh(l,p);
    }
    private static void installModule(Device tray,String key){
        tray.module=Guide.item(key).getDefaultInstance();
        var state=tray.getBlockState();
        if(state.hasProperty(ServerRack.HARDWARE))
            tray.server().setBlockAndUpdate(tray.getBlockPos(),state.setValue(ServerRack.HARDWARE,ServerRack.hardware(tray)));
    }
    private static void populateRear(Device rack,int tier){
        rack.rear[0]=Guide.item("nic_"+tier).getDefaultInstance();
        rack.rear[1]=Guide.item("psu_"+tier).getDefaultInstance();
        ServerRack.sync(rack);rack.power.receiveEnergy(3000000,false);
    }
    private static void populate(Device rack,int tier){
        var right=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        var ram=ServerRack.neighbor(rack,right);
        installModule(rack,"cpu_"+tier);
        installModule(ram,"ram_"+tier);
        installModule(ServerRack.neighbor(ram,Direction.DOWN),"gpu_"+tier);
        populateRear(rack,tier);
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void providerRotation(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var ctrl=place(l,p,"controller");ctrl.activeUntil=l.getGameTime()+100;
        var prov=place(l,p.above(),"provider");var rack=place(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var drive=place(l,p.east(),"drive");
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var item=new ItemStack(Items.IRON_INGOT);var out=new ItemStack(Items.COMPARATOR);
        disk.put(Storage.encode(item.copyWithCount(2),l));
        var key=MachinePattern.encode(new ItemStack[]{item},out);
        prov.recipes.add(key);var task=MachinePattern.decode(key);
        for(var side:java.util.List.of(Direction.SOUTH,Direction.NORTH))
            l.setBlockAndUpdate(prov.getBlockPos().relative(side),net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var grid=Grid.scan(rack);BlockPos previous=null;
        for(int i=0;i<2;i++){
            h.assertTrue(!task.step(grid,rack,key) && rack.furnace!=null && !rack.furnace.equals(previous),"alternate equivalent machines");
            previous=rack.furnace;
            var box=(net.minecraft.world.Container)l.getBlockEntity(previous);
            h.assertTrue(box.getItem(0).is(Items.IRON_INGOT),"ingredient");
            box.setItem(0,out.copy());
            h.assertTrue(task.step(grid,rack,key),"product");
        }
        h.assertTrue(disk.find(out).count==2 && disk.find(item)==null,"two products");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void wirelessRange(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(10);
        var player=FakePlayerFactory.getMinecraft(l);var original=player.position();
        var ctrl=place(l,p,"controller");ctrl.activeUntil=l.getGameTime()+80;
        var host=place(l,p.above(),"terminal");ctrl.owner=host.owner=player.getUUID();
        var remote=Guide.item("wireless_terminal").getDefaultInstance();
        WirelessTerminal.bind(player,host,remote);
        try{
            player.setPos(p.getCenter().add(40,0,0));
            h.assertTrue(WirelessTerminal.resolve(player,remote)==null,"range");
            var amp=place(l,p.above(2),"range_booster");amp.owner=host.owner;
            h.assertTrue(WirelessTerminal.resolve(player,remote)==host,"range booster");
            player.setPos(p.getCenter().add(180,0,0));
            h.assertTrue(WirelessTerminal.resolve(player,remote)==null,"boost limit");
            var relay=place(l,p.above(2),"dimensional_relay");relay.owner=host.owner;
            h.assertTrue(WirelessTerminal.resolve(player,remote)==host,"relay");
            var nether=l.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            if(nether!=null){
                var far=FakePlayerFactory.getMinecraft(nether);
                h.assertTrue(WirelessTerminal.resolve(far,remote)==host,"interdimensional");
                l.removeBlock(p.above(2),false);
                h.assertTrue(WirelessTerminal.resolve(far,remote)==null,"no interdimensional without relay");
            }
            player.setPos(p.getCenter());
            host.owner=UUID.randomUUID();
            h.assertTrue(WirelessTerminal.resolve(player,remote)==null,"access");
            host.owner=player.getUUID();host.identity=UUID.randomUUID();
            h.assertTrue(WirelessTerminal.resolve(player,remote)==null,"stale binding");
        }finally{player.setPos(original);}
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void providerRoutes(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(11);
        var c=place(l,p,"controller");c.activeUntil=l.getGameTime()+20;
        var drive=place(l,p.east(),"drive");var rack=place(l,p.west(),"mini_rack");
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var prov=place(l,p.above(),"provider");var pos=p.above(2);
        l.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var container=(net.minecraft.world.Container)l.getBlockEntity(pos);
        var iron=new ItemStack(Items.IRON_INGOT);var result=new ItemStack(Items.COMPARATOR);
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        disk.put(Storage.encode(iron,l));
        var route=new PatternRoute();route.values[0]=8*4+1;route.values[9]=8*7+2;
        var key=route.encode(MachinePattern.encode(new ItemStack[]{iron},result));
        var task=MachinePattern.decode(key);prov.recipes.add(key);
        prov.upgrades[0]=Guide.item("capacity_card").getDefaultInstance();prov.upgrades[1]=Guide.item("acceleration_card").getDefaultInstance();
        prov.blocking=true;
        h.assertTrue(prov.providerSpeed()==2 && prov.patternLimit()==27 && task!=null,"provider levels");
        h.assertTrue(PatternRoute.face(5,prov.getBlockState(),Direction.DOWN)==prov.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getClockWise(),"facing");
        var g=Grid.scan(rack);
        container.setItem(0,new ItemStack(Items.STONE));
        h.assertTrue(!task.step(g,rack,key)&&disk.total()==1,"occupied");
        container.clearContent();task.step(g,rack,key);
        h.assertTrue(container.getItem(3).is(Items.IRON_INGOT) && disk.total()==0,"slot four");
        container.clearContent();container.setItem(1,result.copy());
        h.assertTrue(!task.step(g,rack,key)&&disk.total()==0,"skip wrong slot");
        container.setItem(6,result.copy());
        h.assertTrue(task.step(g,rack,key)&&disk.total()==1&&container.getItem(1).is(Items.COMPARATOR),"return slot seven");
        h.assertTrue(MachinePattern.decode(key+"?0=2")==null,"malformed route");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void bulkFluidCraft(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(10);
        var ctrl=place(l,p,"controller");ctrl.activeUntil=l.getGameTime()+50;
        var rack=place(l,p.west(),"mini_rack");rack.module=Guide.item("compute_basic").getDefaultInstance();
        var drive=place(l,p.east(),"drive");var provider=place(l,p.above(),"provider");
        var pos=p.above(2);var tower=place(l,pos,"mixing_tower");
        var center=pos.relative(tower.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        for(int y=0;y<2;y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var at=center.offset(x,y,z);
            if((x!=0||z!=0)&&!at.equals(pos))place(l,at,"tower_casing");
        }
        var pure=ProcessFluid.icon(fluidId("demin_water"),750);
        var pg=ProcessFluid.icon(fluidId("pg_concentrate"),250);
        var out=ProcessFluid.icon(fluidId("coolant"),1000);
        drive.bays[0]=pure.copy();drive.bays[1]=pg.copy();drive.bays[2]=Reservoir.ssd(false).getDefaultInstance();
        var id=MachinePattern.encode(new ItemStack[]{pure,pg},out);
        var task=MachinePattern.decode(id);
        h.assertTrue(task!=null && task.parts.size()==2,"dual inputs");
        provider.recipes.add(id);var g=Grid.scan(rack);
        h.assertTrue(!Manufacturing.order(g,id,2).startsWith("Pedido aceito"),"no double spend");
        h.assertTrue(Manufacturing.order(g,id,1).startsWith("Pedido aceito"),"tower order");
        h.assertTrue(!task.step(g,rack,id) && rack.sent==1,"water");
        rack.recipes.add(id);rack.paused=true;
        Manufacturing.cancel(rack);
        h.assertTrue(!rack.paused && rack.recipes.size()==1 && rack.sent==1 && rack.furnace.equals(pos),"finish only dispatched work");
        var tag=rack.saveWithoutMetadata(l.registryAccess());rack.resetDispatch();rack.loadWithComponents(tag,l.registryAccess());
        h.assertTrue(!task.step(g,rack,id) && rack.sent==2,"concentrate");
        tower.power.receiveEnergy(4000,false);tower.thermal.tick();
        h.assertTrue(task.step(g,rack,id) && ProcessFluid.available(g,fluidId("coolant"))==1000 && tower.thermal.out().isEmpty(),"fluid returned");
        rack.recipes.clear();
        var raw=ProcessFluid.icon(net.minecraft.resources.ResourceLocation.parse("minecraft:water"),1000);
        var batch=ProcessFluid.icon(fluidId("demin_water"),1000);
        var treat=MachinePattern.encode(new ItemStack[]{raw},batch);
        drive.bays[0]=raw.copy();drive.bays[1]=pg.copy();provider.recipes.add(treat);
        h.assertTrue(Manufacturing.order(g,id,1).startsWith("Pedido aceito") && rack.recipes.equals(java.util.List.of(treat,id)),"1000 mB precursor supplies 750 mB");
        var named=new ItemStack(Items.IRON_INGOT);
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Nexus ! *"));
        var custom=MachinePattern.decode(MachinePattern.encode(new ItemStack[]{named},named.copyWithCount(2)));
        h.assertTrue(custom!=null && ItemStack.isSameItemSameComponents(custom.parts.getFirst(),named) && custom.product.getCount()==2,"custom component roundtrip");
        h.succeed();
    }
    private static net.minecraft.resources.ResourceLocation fluidId(String key){
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Nexus.ID,key);
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void modularCooling(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(12);
        var a=place(l,p,"server_rack");completeRack(a);
        var front=a.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();var rear=front.getOpposite();
        var blade=place(l,p.relative(right),"compute_shelf");populate(a,5);
        var pipe=place(l,p.below().relative(rear),"coolant_pipe");
        var pos=p.below().relative(rear,2);
        var plant=place(l,pos,"cooling_plant");
        var pump=place(l,pos.above(),"pump");
        var radiator=place(l,pos.above(2),"radiator");
        plant.thermal.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(ServerRack.cooling(a)==0,"raw water rejected");
        charge(plant,ThermalFluids.PURE,1000);
        h.assertTrue(ServerRack.cooling(a)==720 && ThermalGrid.read(a,false).heat()==516,"one server");
        var b=place(l,p.relative(right,2),"server_rack");completeRack(b);populate(b,5);
        var x=ThermalGrid.read(a,false);var y=ThermalGrid.read(b,false);
        h.assertTrue(x.bonus()==15 && x.heat()==594 && y.heat()==594 && x.total()==1188,"bank heat "+x+" "+y);
        blade.recipes.add("minecraft:stick");
        h.assertTrue(ThermalGrid.read(a,false).heat()==603,"legacy queue still adds heat");
        blade.recipes.clear();
        h.assertTrue(x.supply()+y.supply()<=720 && y.supply()>0,"single feed shared");
        ServerRack.service(a);ServerRack.service(b);
        h.assertTrue(a.temperature>25 && b.temperature>25,"shared overload");
        plant.thermal.drain(1000,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);charge(plant,ThermalFluids.MIX,5000);
        h.assertTrue(ThermalGrid.read(plant,false).capacity()==1200 && ServerRack.cooling(b)>=594,"synthetic");
        for(int i=3;i<=6;i++)place(l,pos.above(i),"radiator");
        h.assertTrue(ThermalGrid.read(a,false).capacity()==4800,"pump limit");
        place(l,pos.above(7),"pump");
        h.assertTrue(ThermalGrid.read(a,false).capacity()==6000,"modular expansion");
        l.removeBlock(pipe.getBlockPos(),false);
        h.assertTrue(ServerRack.cooling(b)==0,"pipe disconnected");
        place(l,pipe.getBlockPos(),"coolant_pipe");
        blade.owner=UUID.randomUUID();
        h.assertTrue(ServerRack.cooling(b)==0 && ThermalGrid.read(a,false).bonus()==0,"owner isolation");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void pg25ControllerPersistence(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var tower=place(l,p,"mixing_tower");
        var limits=new dev.nexusstorage.core.Pg25Loop.Limits(16000,1,1000,1000);
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        var makeup=new net.neoforged.neoforge.fluids.capability.templates.FluidTank(16000);
        var fluid=ThermalFluids.MIX.source.get();
        makeup.fill(new net.neoforged.neoforge.fluids.FluidStack(fluid,1000),execute);
        var first=tower.thermal.circuit.advance(limits,makeup,false,true,1);
        h.assertTrue(first.freshAccepted()==1000 && first.state().cold()==0 && makeup.isEmpty(),"warm makeup debited");
        var stalled=tower.thermal.circuit.advance(limits,null,false,true,1);
        h.assertTrue(stalled.compressed()==0,"requires FE");
        tower.power.receiveEnergy(500,false);
        var worked=tower.thermal.circuit.advance(limits,null,false,true,1);
        h.assertTrue(worked.compressed()==500 && tower.power.getEnergyStored()==0,"budget capped");
        tower.thermal.circuit.advance(limits,null,true,true,1);
        makeup.fill(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PURE.source.get(),1000),execute);
        var wrong=tower.thermal.circuit.advance(limits,makeup,false,true,1);
        h.assertTrue(wrong.freshAccepted()==0 && makeup.getFluidAmount()==1000,"reject fluid other than PG25");
        makeup.drain(1000,execute);
        makeup.fill(new net.neoforged.neoforge.fluids.FluidStack(fluid,16000),execute);
        var paused=tower.thermal.circuit.advance(limits,makeup,false,false,1);
        h.assertTrue(paused.freshAccepted()==0 && makeup.getFluidAmount()==16000,"paused makeup stays in source");
        var toppedUp=tower.thermal.circuit.advance(limits,makeup,false,true,1);
        h.assertTrue(toppedUp.freshAccepted()==15500 && makeup.getFluidAmount()==500,"debit only available space");
        tower.thermal.out().fill(new net.neoforged.neoforge.fluids.FluidStack(fluid,250),execute);
        tower.power.receiveEnergy(123,false);
        var copy=new Device(p,tower.getBlockState());
        copy.loadWithComponents(tower.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        h.assertTrue(copy.thermal.circuit.state().equals(tower.thermal.circuit.state()),"persist all stages");
        h.assertTrue(copy.thermal.circuit.state().lossRemainder()==2,"persist fractional loss");
        h.assertTrue(copy.thermal.out().getFluidAmount()==250 && copy.power.getEnergyStored()==123,"legacy tank and FE preserved separately");
        System.out.println("PG25_MAKEUP_PASS exact debit, pause, wrong fluid, partial capacity, legacy NBT and FE");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void thermalModes(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var d=place(l,p,"demineralizer");
        var water=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,16000);
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        d.thermal.fill(water,execute);
        d.power.receiveEnergy(32000,false);
        for(int mode=0;mode<=4;mode++){
            d.thermal.configure(mode+1);
            int before=d.thermal.out().getFluidAmount();
            for(int i=0;i<4;i++)d.thermal.tick();
            h.assertTrue(d.thermal.out().getFluidAmount()-before==(mode==0?4:mode)*1000,"mode "+mode);
        }
        d.thermal.configure(2);
        for(int i=0;i<3;i++)d.thermal.tick();
        d.thermal.configure(0);
        d.loadWithComponents(d.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        d.thermal.tick();
        h.assertTrue(!d.thermal.enabled && d.thermal.mode==1 && d.thermal.progress()==3,"pause 75%");
        d.thermal.configure(0);
        d.thermal.tick();
        h.assertTrue(d.thermal.production==1000 && d.power.getEnergyStored()==2000,"resume once");
        d.thermal.configure(1);
        d.thermal.tick();
        d.thermal.fill(water,execute);
        d.thermal.tick();
        h.assertTrue(d.thermal.status.equals("Saída cheia") && d.thermal.tanks[0].getFluidAmount()==16000,"no overflow");
        d.thermal.drain(1000,execute);
        d.thermal.tick();
        h.assertTrue(d.thermal.status.equals("Falta energia") && d.thermal.tanks[0].getFluidAmount()==16000,"no FE");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void pg25Mixer(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(2,2,2)).above(12);
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        var controller=Nexus.DEVICES.get(Pg25Mixer.ID).get();
        l.setBlockAndUpdate(p,controller.defaultBlockState().setValue(facing,Direction.NORTH));
        var d=(Device)l.getBlockEntity(p);
        var fluid=net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK;
        var energy=net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK;
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        var sim=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
        var pure=new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PURE.source.get(),5250);
        var pg=new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PG.source.get(),1750);
        var raw=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000);
        var waterPos=p.east().south().below();
        var concPos=p.west().south().below();
        var outPos=p.south().below();
        var powerPos=p.south();
        // Explicit back row positions, as viewed from the front (north).
        for(int x=-1;x<=1;x++)for(int y=0;y<2;y++)for(int z=0;z<2;z++){
            var at=p.offset(x,-y,z);
            if(at.equals(p))continue;
            String id=at.equals(waterPos)?Pg25Mixer.WATER:at.equals(concPos)?Pg25Mixer.CONCENTRATE:
                at.equals(outPos)?Pg25Mixer.OUTPUT:at.equals(powerPos)?Pg25Mixer.ENERGY:Pg25Mixer.CASING;
            l.setBlockAndUpdate(at,Nexus.DEVICES.get(id).get().defaultBlockState().setValue(facing,Direction.NORTH));
        }
        var water=l.getCapability(fluid,waterPos,Direction.SOUTH);
        var conc=l.getCapability(fluid,concPos,Direction.SOUTH);
        var out=l.getCapability(fluid,outPos,Direction.SOUTH);
        var power=l.getCapability(energy,powerPos,Direction.SOUTH);
        h.assertTrue(Pg25Mixer.formed(d)&&water!=null&&conc!=null&&out!=null&&power!=null,"formed and rear ports");
        h.assertTrue(l.getCapability(fluid,p,Direction.SOUTH)==null&&l.getCapability(energy,p,Direction.SOUTH)==null
            && l.getCapability(fluid,waterPos,Direction.UP)==null&&l.getCapability(energy,powerPos,Direction.NORTH)==null,"no bypass");
        h.assertTrue(water.fill(raw,execute)==0&&water.fill(pg,execute)==0&&out.fill(pure,execute)==0
            &&conc.fill(pure,execute)==0&&water.fill(pure,sim)==5250&&water.getFluidInTank(0).isEmpty(),"filters and simulation");
        h.assertTrue(water.fill(pure,execute)==5250&&conc.fill(pg,execute)==1750&&power.receiveEnergy(27999,false)==27999,"inputs");
        h.assertTrue(water.drain(1000,execute).isEmpty()&&power.extractEnergy(1000,false)==0,"one way");
        var wall=(Device)l.getBlockEntity(p.east());
        wall.owner=java.util.UUID.randomUUID();d.thermal.tick();
        h.assertTrue(d.thermal.production==0&&power.receiveEnergy(1,false)==0&&water.fill(pure,execute)==0,"foreign casing blocks cached ports");
        wall.owner=d.owner;
        d.thermal.tick();
        h.assertTrue(d.thermal.production==6000&&power.getEnergyStored()==3999&&water.getFluidInTank(0).getAmount()==750,"exact six batches");
        power.receiveEnergy(1,false);d.thermal.tick();
        h.assertTrue(d.thermal.production==1000&&out.getFluidInTank(0).getAmount()==7000&&power.getEnergyStored()==0,"exact seventh batch");
        h.assertTrue(wall.getBlockState().getValue(Chassis.MixerCasing.SECTION)>0,"assembled visuals");
        var tag=d.saveWithoutMetadata(l.registryAccess());
        d.loadWithComponents(tag,l.registryAccess());
        h.assertTrue(out.getFluidInTank(0).getAmount()==7000,"saved product");
        l.removeBlock(p.east(),false);d.thermal.tick();
        h.assertTrue(d.thermal.production==0&&out.drain(1000,execute).isEmpty(),"disassembly blocks cached access");
        l.setBlockAndUpdate(p.east(),Nexus.DEVICES.get(Pg25Mixer.CASING).get().defaultBlockState().setValue(facing,Direction.NORTH));
        h.assertTrue(out.drain(1000,execute).getAmount()==1000&&out.getFluidInTank(0).getAmount()==6000,"reassembly preserves contents");
        // Turn the whole structure and verify orientation-relative roles.
        for(var dir:java.util.List.of(Direction.EAST,Direction.SOUTH,Direction.WEST)){
            var base=p.above(4+dir.ordinal()*3);
            l.setBlockAndUpdate(base,controller.defaultBlockState().setValue(facing,dir));
            var rotated=(Device)l.getBlockEntity(base);
            for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
                if(x==0&&z==0&&y==0)continue;
                l.setBlockAndUpdate(Pg25Mixer.at(rotated,x,z,y),Nexus.DEVICES.get(Pg25Mixer.expected(x,z,y)).get().defaultBlockState().setValue(facing,dir));
            }
            h.assertTrue(Pg25Mixer.formed(rotated)&&Pg25Mixer.controller((Device)l.getBlockEntity(Pg25Mixer.at(rotated,1,1,1)))==rotated,"rotation "+dir);
        }
        System.out.println("PG25_MIXER_PASS ports, exact recipe, assembly, rotation, cache, persistence");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void pg25VTower(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(15);
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        var fluid=net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK;
        var energy=net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK;
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        var sim=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
        var mix=new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.MIX.source.get(),16000);
        var raw=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000);
        for(var s:Pg25Tower.LAYOUTS){
            var origin=p.above(s.offset()==0?0:s.offset()==12?8:20);
            l.setBlockAndUpdate(origin,Nexus.DEVICES.get(s.id()).get().defaultBlockState().setValue(facing,Direction.NORTH));
            var d=(Device)l.getBlockEntity(origin);
            for(int y=0;y<s.h();y++)for(int z=0;z<s.depth();z++)for(int x=0;x<s.w();x++){
                var id=s.expected(x,z,y);
                if(id!=null&&!id.equals(s.id()))l.setBlockAndUpdate(Pg25Tower.at(d,s,x,z,y),Nexus.DEVICES.get(id).get().defaultBlockState().setValue(facing,Direction.NORTH));
            }
            h.assertTrue(Pg25Tower.formed(d),s.id()+" formed");
            var makeup=Pg25Tower.at(d,s,0,s.depth()-1,0);
            var fe=Pg25Tower.at(d,s,s.w()-1,s.depth()-1,0);
            var dual=Pg25Tower.at(d,s,s.mid(),s.depth()-1,0);
            var f=l.getCapability(fluid,makeup,Direction.SOUTH);
            var e=l.getCapability(energy,fe,Direction.SOUTH);
            h.assertTrue(f!=null&&e!=null&&e.getMaxEnergyStored()==s.rate()*48,s.id()+" ports and 30s buffer");
            h.assertTrue(l.getCapability(fluid,dual,Direction.SOUTH)==null&&l.getCapability(fluid,origin,Direction.NORTH)==null
                &&l.getCapability(energy,origin,Direction.SOUTH)==null&&l.getCapability(energy,fe,Direction.UP)==null,"no bypass");
            h.assertTrue(f.fill(raw,execute)==0&&f.fill(mix,sim)==16000&&f.getFluidInTank(0).isEmpty(),"validated inputs");
            h.assertTrue(f.fill(mix,execute)==16000&&e.receiveEnergy(s.energy()+1,false)==s.energy(),"input capacity");
            h.assertTrue(f.drain(1,execute).isEmpty()&&e.extractEnergy(1,false)==0,"one-way ports");
            d.thermal.tick();d.thermal.tick();
            h.assertTrue(d.thermal.circulated==0&&d.thermal.circuit.state().cold()>0,"no flow without bank");
            var wall=Pg25Tower.at(d,s,0,0,0);
            var wallDevice=(Device)l.getBlockEntity(wall);
            h.assertTrue(wallDevice.getBlockState().getValue(Chassis.VTowerCasing.SECTION)==s.section(0,0,0),"assembled section");
            if(s.id().equals(Pg25Tower.SMALL)){
                var pipe=dual.south();place(l,pipe,Pg25Tower.PIPE);
                var rackPos=pipe.south().above();
                l.setBlockAndUpdate(rackPos,Nexus.DEVICES.get("server_rack").get().defaultBlockState().setValue(facing,Direction.SOUTH));
                var rack=(Device)l.getBlockEntity(rackPos);
                completeRack(rack);populate(rack,6);
                var ports=Cabinet.thermalPorts(rack);
                h.assertTrue(ports.size()==2&&ports.stream().allMatch(n->n.getBlockState().getValue(Cabinet.THERMAL_PORT)),"two physical rear ports");
                h.assertTrue(Cabinet.thermalHead(rack,Direction.NORTH)==null&&Cabinet.thermalHead(ports.getFirst(),Direction.SOUTH)==null,"wrong row and front rejected");
                var adjacent=rackPos.relative(Direction.EAST,2);
                l.setBlockAndUpdate(adjacent,Nexus.DEVICES.get("server_rack").get().defaultBlockState().setValue(facing,Direction.SOUTH));
                var other=(Device)l.getBlockEntity(adjacent);completeRack(other);populate(other,6);
                h.assertTrue(!ThermalGrid.read(other,false).v8Connected(),"proximity alone cannot connect PG25");
                h.assertTrue(ThermalGrid.read(rack,false).v8Connected(),"native dual network");
                var before=d.thermal.circuit.state();int f0=f.getFluidInTank(0).getAmount(),e0=e.getEnergyStored();
                d.thermal.tick();
                var after=d.thermal.circuit.state();int flow=d.thermal.circulated;
                int lost=(flow*2+before.lossRemainder())/5;
                h.assertTrue(flow>0&&ThermalGrid.read(rack,false).supply()>0&&ThermalGrid.read(other,false).supply()==0,"actual cooling only at physical port");
                var extension=pipe.east();place(l,extension,Pg25Tower.PIPE);place(l,pipe.east(2),Pg25Tower.PIPE);
                h.assertTrue(ThermalGrid.read(other,false).v8Connected(),"second socket and branch connect adjacent rack");
                l.removeBlock(extension,false);
                h.assertTrue(!ThermalGrid.read(other,false).v8Connected(),"cut extension disconnects second rack");l.removeBlock(pipe.east(2),false);
                h.assertTrue(before.hot()+before.warm()+before.cold()+f0-after.hot()-after.warm()-after.cold()-f.getFluidInTank(0).getAmount()==lost,"exact mass balance");
                h.assertTrue(e.getEnergyStored()<e0,"energy consumed");
                var tag=d.saveWithoutMetadata(l.registryAccess());d.loadWithComponents(tag,l.registryAccess());
                h.assertTrue(d.thermal.circuit.state().equals(after),"persistent loop");
                l.removeBlock(pipe,false);d.thermal.tick();
                h.assertTrue(d.thermal.circulated==0&&ThermalGrid.read(rack,false).supply()==0,"broken duct stops flow");
            }
            l.removeBlock(wall,false);d.thermal.tick();
            h.assertTrue(!Pg25Tower.formed(d)&&f.fill(mix,execute)==0&&e.receiveEnergy(1,false)==0&&d.thermal.circulated==0,"incomplete rejects cached ports");
            l.setBlockAndUpdate(wall,Nexus.DEVICES.get(Pg25Tower.CASING).get().defaultBlockState().setValue(facing,Direction.NORTH));
            h.assertTrue(Pg25Tower.formed(d),"repair");
            // Nominal steady state with uninterrupted makeup, no external FE.
            var steady=new Pg25Controller(d);
            var stateTag=new net.minecraft.nbt.CompoundTag();
            var balances=new net.minecraft.nbt.CompoundTag();
            balances.putInt("warm",s.rate());balances.putInt("cold",s.rate());
            stateTag.put("pg25Circuit",balances);steady.load(stateTag);
            var feed=new net.neoforged.neoforge.fluids.capability.templates.FluidTank(s.rate());
            d.power.receiveEnergy(s.energy(),false);
            var limits=new dev.nexusstorage.core.Pg25Loop.Limits(s.tank(),s.rate(),s.rate(),s.rate());
            for(int sec=0;sec<30;sec++){
                feed.setFluid(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.MIX.source.get(),s.rate()*2/5));
                h.assertTrue(steady.advance(limits,feed,true,true,1).circulated()==s.rate(),"nominal flow second "+sec);
            }
            h.assertTrue(d.power.getEnergyStored()==0,"30s nominal energy only "+s.id());

        }
        System.out.println("PG25_V_TOWER_PASS 3 layouts, ports, energy, mass, persistence, disconnection");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void coolantProduction(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var machine=place(l,p,"demineralizer");
        var mixer=place(l,p.above(2),"pg_mixer");
        var pos=p.above(5);
        var tower=place(l,pos,"mixing_tower");
        var center=pos.relative(tower.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        var simulate=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
        var water=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000);
        var handler=l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,p,Direction.UP);
        h.assertTrue(handler.fill(water,simulate)==1000 && handler.getFluidInTank(0).isEmpty(),"simulation");
        handler.fill(water,execute);
        machine.power.receiveEnergy(1999,false);machine.thermal.tick();
        h.assertTrue(handler.drain(1000,simulate).isEmpty() && machine.power.getEnergyStored()==1999,"energy gate");
        machine.power.receiveEnergy(1,false);machine.thermal.tick();
        h.assertTrue(mixer.thermal.fill(handler.drain(250,execute),execute)==250,"treated feed");
        var inputs=l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,mixer.getBlockPos(),Direction.UP);
        inputs.insertItem(0,new ItemStack(Items.SUGAR,4),false);inputs.insertItem(1,new ItemStack(Items.SLIME_BALL),false);
        mixer.power.receiveEnergy(1000,false);mixer.thermal.tick();
        h.assertTrue(mixer.thermal.out().isEmpty() && inputs.getStackInSlot(0).getCount()==4,"missing redstone");
        inputs.insertItem(2,new ItemStack(Items.REDSTONE),false);mixer.thermal.tick();
        h.assertTrue(tower.thermal.fill(water,execute)==0,"raw water blocked");
        tower.thermal.fill(handler.drain(750,execute),execute);
        tower.thermal.fill(mixer.thermal.drain(250,execute),execute);
        tower.power.receiveEnergy(100000,false);tower.thermal.tick();
        h.assertTrue(tower.thermal.out().isEmpty(),"incomplete tower");
        for(int y=0;y<3;y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var at=center.offset(x,y,z);
            if((x!=0||z!=0)&&!at.equals(pos))place(l,at,"tower_casing");
        }
        tower.thermal.tick();
        h.assertTrue(tower.thermal.height()==3 && tower.thermal.out().getFluidAmount()==1000 && tower.thermal.rate()==1200,"PG25 output");
        var wall=(Device)l.getBlockEntity(center.east().above(2));
        h.assertTrue(wall.getBlockState().getValue(Chassis.TowerWall.COURSE)==3&&Chassis.TowerWall.controller(wall)==tower,"active fan cap");
        charge(tower,ThermalFluids.PURE,12000);charge(tower,ThermalFluids.PG,4000);
        tower.thermal.configure(0);
        tower.thermal.tick();
        h.assertTrue(tower.thermal.out().getFluidAmount()==1000 && tower.power.getEnergyStored()==96000,"pause");
        tower.thermal.configure(0);
        tower.thermal.configure(2);
        tower.thermal.tick();
        h.assertTrue(tower.thermal.production==0,"quarter waits");
        tower.thermal.tick();
        h.assertTrue(tower.thermal.production==1000,"quarter throughput");
        tower.thermal.tick();
        tower.thermal.tick();
        tower.thermal.configure(1);
        h.assertTrue(tower.thermal.out().getFluidAmount()==3000,"scale by height");
        for(int i=0;i<9;i++)tower.thermal.tick();
        h.assertTrue(tower.thermal.out().getFluidAmount()==16000 && tower.thermal.getFluidInTank(0).getAmount()==750 && tower.power.getEnergyStored()==36000,"full output stops");
        var copy=new Device(pos,tower.getBlockState());
        copy.loadWithComponents(tower.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        h.assertTrue(copy.thermal.drain(1000,execute).getFluid()==ThermalFluids.MIX.source.get() && copy.thermal.out().getFluidAmount()==15000,"persist fluid");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void externalCooling(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var rack=place(l,p,"server_rack");completeRack(rack);
        var rear=p.south().below();
        for(var wrong:java.util.List.of(p.north().below(),p.above(),p.south(),p.below(2))){
            place(l,wrong,"heat_sink");
            h.assertTrue(ServerRack.cooling(rack)==0,"cooler requires a row-two rear socket");
            l.removeBlock(wrong,false);
        }
        place(l,rear,"heat_sink");
        h.assertTrue(ServerRack.cooling(rack)==96,"left thermal socket");
        var cold=place(l,rear.west(),"chiller");
        charge(cold,ThermalFluids.MIX,1000);
        h.assertTrue(ServerRack.cooling(rack)==384,"right socket accepts the best external cooler");
        cold.owner=UUID.randomUUID();
        h.assertTrue(ServerRack.cooling(rack)==96,"private cooler excluded");
        var other=place(l,p.south(2),"server_rack",Direction.SOUTH);completeRack(other);
        h.assertTrue(ServerRack.cooling(rack)==0&&ServerRack.cooling(other)==0,"no shared cooler");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void rackThermals(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,3,2));
        var rack=place(l,p,"server_rack");var coolingPos=p.below().south();
        var sink=place(l,coolingPos,"heat_sink");var drive=place(l,p.above(),"drive");
        var fake=FakePlayerFactory.getMinecraft(l);
        rack.owner=drive.owner=sink.owner=fake.getUUID();
        completeRack(rack);var cpu=Guide.item("cpu_1").getDefaultInstance();
        rack.use(fake,cpu,Direction.NORTH);h.assertTrue(!cpu.isEmpty(),"closed rack");
        fake.setShiftKeyDown(true);
        rack.use(fake,ItemStack.EMPTY,Direction.SOUTH);
        h.assertTrue(!Cabinet.accessible(rack),"rear must not open");
        rack.use(fake,ItemStack.EMPTY,Direction.NORTH);
        fake.setShiftKeyDown(false);
        rack.use(fake,cpu,Direction.NORTH);
        h.assertTrue(cpu.isEmpty() && ServerRack.tier(rack,0)==1,"insert CPU");
        fake.setPos(p.getCenter());
        var panel=new Panel(41,fake.getInventory(),rack,false);
        h.assertTrue(panel.stillValid(fake),"open rack panel");
        Cabinet.toggle(rack);h.assertTrue(!panel.stillValid(fake),"closed panel denied");
        Cabinet.toggle(rack);
        panel.clicked(29,0,ClickType.PICKUP,fake);
        h.assertTrue(rack.module.isEmpty(),"remove CPU via panel");
        var returned=fake.getInventory().removeItem(fake.getInventory().findSlotMatchingItem(Guide.item("cpu_1").getDefaultInstance()),1);
        rack.use(fake,returned,Direction.NORTH);
        h.assertTrue(ServerRack.tier(rack,0)==1,"reinstall CPU");
        ServerRack.neighbor(rack,Direction.WEST).use(fake,Guide.item("ram_1").getDefaultInstance(),Direction.NORTH);
        ((Device)l.getBlockEntity(p.west().below())).use(fake,Guide.item("gpu_1").getDefaultInstance(),Direction.NORTH);
        rack.use(fake,Guide.item("nic_1").getDefaultInstance(),Direction.SOUTH,.84);
        ((Device)l.getBlockEntity(p.below())).use(fake,Guide.item("psu_1").getDefaultInstance(),Direction.SOUTH);
        ServerRack.service(rack);h.assertTrue(!rack.running,"unpowered");
        var cap=l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,p.west().below(),Direction.DOWN);
        h.assertTrue(cap!=null && cap.receiveEnergy(20000,false)==20000,"rack FE");
        ServerRack.service(rack);
        h.assertTrue(rack.running && Grid.scan(drive).online(drive) && Grid.scan(drive).capacity==16,"basic router");
        fake.setShiftKeyDown(true);
        rack.use(fake,ItemStack.EMPTY,Direction.NORTH,.84);
        h.assertTrue(!rack.running && !Grid.scan(drive).online(drive) && fake.getMainHandItem().is(Guide.item("cpu_1")),"hot unplug");
        fake.setShiftKeyDown(false);fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        populate(rack,6);rack.rear[1]=Guide.item("psu_1").getDefaultInstance();
        ServerRack.service(rack);h.assertTrue(!rack.running,"overload");
        populate(rack,6);
        for(int i=0;i<6;i++)ServerRack.service(rack);
        h.assertTrue(rack.tripped && !rack.running,"thermal cutoff");
        var saved=rack.saveWithoutMetadata(l.registryAccess());int temperature=rack.temperature;
        rack.tripped=false;rack.temperature=25;rack.module=ItemStack.EMPTY;
        rack.loadWithComponents(saved,l.registryAccess());
        h.assertTrue(rack.tripped && rack.temperature==temperature && ServerRack.capacity(rack)==2048,"thermal persistence");
        var cooler=place(l,coolingPos,"chiller");cooler.owner=rack.owner;
        charge(cooler,ThermalFluids.MIX,1000);
        for(var d:java.util.List.of(place(l,coolingPos.west(),"pump"),place(l,coolingPos.west().below(),"radiator"),place(l,coolingPos.below(),"coolant_pipe")))d.owner=rack.owner;
        h.assertTrue(ServerRack.cooling(rack)==1200,"closed loop");
        for(int i=0;i<15;i++)ServerRack.service(rack);
        h.assertTrue(rack.running && !rack.tripped && rack.temperature<=55,"recovery");
        l.removeBlock(coolingPos.below(),false);
        h.assertTrue(ServerRack.cooling(rack)==384,"broken loop");
        System.out.println("INFRA rack door, components, FE, removal, overload, thermal NBT, water loop, recovery passed");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void configurableHardware(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,3,2)).above(8);
        var fake=FakePlayerFactory.getMinecraft(l);
        var rack=place(l,p,"server_rack");rack.owner=fake.getUUID();
        var face=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=face.getCounterClockWise();
        var a=place(l,p.relative(right),"compute_shelf");
        var b=place(l,p.below(),"compute_shelf");
        var c=place(l,p.below().relative(right),"compute_shelf");
        var drive=place(l,p.below(2),"drive");
        var extra=place(l,p.below(2).relative(right),"compute_shelf");
        for(var d:java.util.List.of(a,b,c,drive,extra))d.owner=rack.owner;
        Cabinet.refresh(l,p);populateRear(rack,2);installModule(rack,"cpu_2");
        var cpu=Guide.item("cpu_3").getDefaultInstance();
        a.use(fake,cpu,face);h.assertTrue(!cpu.isEmpty(),"closed door");
        Cabinet.toggle(rack);
        a.use(fake,cpu,face);
        b.use(fake,Guide.item("ram_4").getDefaultInstance(),face);
        c.use(fake,Guide.item("gpu_4").getDefaultInstance(),face);
        drive.use(fake,Guide.item("ram_2").getDefaultInstance(),face);
        extra.use(fake,Guide.item("cpu_6").getDefaultInstance(),face);
        h.assertTrue(cpu.isEmpty()&&ServerRack.capacity(rack)==128&&ServerRack.steps(rack)==1536&&ServerRack.lanes(rack)==5,"mixed tiers aggregate, NIC cap");
        h.assertTrue(ServerRack.draw(rack)==468,"all components consume FE");
        h.assertTrue(a.getBlockState().getValue(ServerRack.HARDWARE)==1&&b.getBlockState().getValue(ServerRack.HARDWARE)==2&&c.getBlockState().getValue(ServerRack.HARDWARE)==3,"real tray models");
        var copy=new Device(a.getBlockPos(),a.getBlockState());
        copy.loadWithComponents(a.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        h.assertTrue(copy.module.is(Guide.item("cpu_3")),"hardware persists");
        var duplicate=Guide.item("gpu_1").getDefaultInstance();a.use(fake,duplicate,face);
        h.assertTrue(!duplicate.isEmpty(),"occupied shelf rejects replacement");
        fake.setShiftKeyDown(true);
        rack.recipes.add("minecraft:stick");b.use(fake,ItemStack.EMPTY,face);
        h.assertTrue(!b.module.isEmpty(),"active queue protects hardware");
        rack.recipes.clear();b.use(fake,ItemStack.EMPTY,face);
        h.assertTrue(b.module.isEmpty()&&fake.getMainHandItem().is(Guide.item("ram_4"))&&ServerRack.steps(rack)==512,"remove returns component and reduces memory");
        fake.setShiftKeyDown(false);fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        l.removeBlock(b.getBlockPos(),false);
        h.assertTrue(!Cabinet.formed(rack)&&ServerRack.draw(rack)==36,"incomplete cabinet excludes expansion");
        System.out.println("CONFIG_HARDWARE_PASS mixed tiers, repeated CPU, NIC limit, NBT, removal and formation");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void modularShelfOccupancy(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,3,2)).above(8);
        var fake=FakePlayerFactory.getMinecraft(level);
        var rack=place(level,pos,"server_rack");
        rack.owner=fake.getUUID();
        var front=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();
        var shelves=java.util.List.of(place(level,pos.relative(right),"drive"),
            place(level,pos.below(),"storage_shelf"),place(level,pos.below().relative(right),"compute_shelf"),rack);
        for(var shelf:shelves)shelf.owner=rack.owner;
        Cabinet.refresh(level,pos);
        populateRear(rack,2);
        rack.rear[0]=Guide.item("nic_4").getDefaultInstance();
        ServerRack.sync(rack);
        Cabinet.toggle(rack);

        var storage=Storage.get(level);
        var disk=Nexus.DISKS.getFirst().get();
        var legacy=shelves.get(2);
        h.assertTrue(!legacy.readyForCraft()&&legacy.channels()==1,"empty compute shelf is a one-channel storage tray");
        legacy.recipes.add("minecraft:stick");
        h.assertTrue(legacy.readyForCraft()&&storage.insert(legacy,0,disk.getDefaultInstance())==null,"only active legacy queue excludes storage");
        legacy.recipes.clear();

        var hardware=java.util.List.of(Guide.item("cpu_3"),Guide.item("ram_4"),Guide.item("gpu_2"),Guide.item("gpu_1"));
        var registries=level.registryAccess();
        for(int i=0;i<shelves.size();i++){
            var shelf=shelves.get(i);
            for(int slot=0;slot<8;slot++){
                var stack=disk.getDefaultInstance();
                shelf.use(fake,stack,front);
                h.assertTrue(stack.isEmpty()&&storage.mounted(shelf,slot)!=null,"SSD bay "+slot+" on "+shelf.kind);
            }
            var overflow=disk.getDefaultInstance();
            shelf.use(fake,overflow,front);
            h.assertTrue(!overflow.isEmpty(),"ninth SSD rejected on "+shelf.kind);
            var saved=new Device(shelf.getBlockPos(),shelf.getBlockState());
            saved.loadWithComponents(shelf.saveWithoutMetadata(registries),registries);
            h.assertTrue(saved.module.isEmpty()&&ItemStack.matches(saved.bays[7],shelf.bays[7]),"SSD occupancy persists on "+shelf.kind);
            if(shelf==legacy)h.assertTrue(!legacy.readyForCraft(),"SSD tray excludes the legacy queue");

            var component=hardware.get(i).getDefaultInstance();
            shelf.use(fake,component,front);
            h.assertTrue(!component.isEmpty()&&shelf.module.isEmpty(),"SSD tray rejects hardware on "+shelf.kind);
            for(int slot=0;slot<8;slot++)storage.eject(shelf,slot);
            shelf.use(fake,component,front);
            h.assertTrue(component.isEmpty()&&shelf.getBlockState().getValue(ServerRack.HARDWARE)==Math.min(i+1,3),"hardware replaces storage on "+shelf.kind);
            saved.loadWithComponents(shelf.saveWithoutMetadata(registries),registries);
            h.assertTrue(saved.module.is(hardware.get(i))&&saved.bays[7].isEmpty(),"hardware occupancy persists on "+shelf.kind);
            shelf.use(fake,overflow,front);
            h.assertTrue(!overflow.isEmpty()&&storage.insert(shelf,0,overflow)==null&&shelf.bays[0].isEmpty(),"hardware tray rejects SSDs on "+shelf.kind);
            h.assertTrue(!Reservoir.install(shelf,0,Reservoir.ssd(false).getDefaultInstance()),"hardware tray rejects fluid SSDs on "+shelf.kind);
        }
        h.assertTrue(ServerRack.capacity(rack)==128&&ServerRack.steps(rack)==1024&&ServerRack.lanes(rack)==3&&ServerRack.draw(rack)==188,"hardware resources sum across all front positions");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void modularCabinetCapacity(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,3,2)).above(8);
        var rack=place(l,p,"server_rack");completeRack(rack);populateRear(rack,2);
        var front=rack.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var right=front.getCounterClockWise();
        var cpu=(Device)l.getBlockEntity(p.relative(right));
        var ram=(Device)l.getBlockEntity(p.below());
        var storage=Storage.get(l);
        var fake=FakePlayerFactory.getMinecraft(l);rack.owner=fake.getUUID();
        for(var tray:java.util.List.of(cpu,ram,(Device)l.getBlockEntity(p.below().relative(right))))tray.owner=rack.owner;
        Cabinet.refresh(l,p);Cabinet.toggle(rack);
        installModule(cpu,"cpu_2");
        h.assertTrue(ServerRack.capacity(rack)==0,"RAM required");
        installModule(ram,"ram_2");
        var rear=front.getOpposite();
        var sink=place(l,p.below().relative(rear),"heat_sink");sink.owner=rack.owner;
        var provider=place(l,p.relative(rear),"provider");provider.owner=rack.owner;
        var recipe="minecraft:oak_planks";provider.recipes.add(recipe);
        for(int height=2;height<=3;height++){
            var disks=new java.util.ArrayList<Device>();
            disks.add(rack);disks.add((Device)l.getBlockEntity(p.below().relative(right)));
            if(height==3){
                for(var pos:java.util.List.of(p.below(2),p.below(2).relative(right))){
                    var tray=place(l,pos,"storage_shelf");tray.owner=rack.owner;disks.add(tray);
                }
                Cabinet.refresh(l,p);
            }
            for(var tray:disks)for(int i=0;i<8;i++){
                if(!tray.bays[i].isEmpty())continue;
                h.assertTrue(storage.insert(tray,i,Nexus.DISKS.getFirst().get().getDefaultInstance())!=null,"install SSD in "+height+" rows");
            }
            var disk=storage.mounted(rack,0);disk.put(Storage.encode(new ItemStack(Items.OAK_LOG),l));
            ServerRack.service(rack);var g=Grid.scan(rack);
            h.assertTrue(g.online(rack)&&g.disks().size()==16*(height-1)&&ServerRack.lanes(rack)==1,"CPU/RAM SSD capacity in "+height+" rows");
            h.assertTrue(Manufacturing.order(g,recipe,1).startsWith("Pedido aceito")&&rack.recipes.size()==1
                &&rack.drive()&&Grid.scan(rack).disks().contains(disk),"root can queue an order in SSD mode");
            Manufacturing.cancel(rack);
            var removed=new ItemStack[8];
            for(int i=0;i<removed.length;i++)removed[i]=storage.eject(rack,i);
            rack.use(fake,Guide.item("gpu_2").getDefaultInstance(),front);
            ServerRack.service(rack);
            h.assertTrue(Grid.scan(rack).disks().size()==16*(height-1)-8&&ServerRack.lanes(rack)==2,"GPU trades eight SSD slots for a lane");
            fake.setShiftKeyDown(true);rack.use(fake,ItemStack.EMPTY,front);fake.setShiftKeyDown(false);
            fake.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            for(int i=0;i<removed.length;i++)storage.insert(rack,i,removed[i]);
            h.assertTrue(storage.mounted(rack,0)==disk,"SSD identity survives switching back from GPU");
        }
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void dualPowerSupplies(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,3,2));
        var rack=place(l,p,"server_rack");var fake=FakePlayerFactory.getMinecraft(l);
        rack.owner=fake.getUUID();completeRack(rack);
        var sink=place(l,p.below().south(),"heat_sink");sink.owner=rack.owner;
        populate(rack,2);rack.rear[1]=Guide.item("psu_1").getDefaultInstance();ServerRack.sync(rack);
        ServerRack.service(rack);
        h.assertTrue(!rack.running&&ServerRack.supply(rack)==48&&ServerRack.draw(rack)==68,"single PSU insufficient");
        var state=rack.getBlockState();var block=(DeviceBlock)state.getBlock();
        var front=state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var rear=front.getOpposite();var back=p.getCenter().relative(rear,.5);
        var secondPos=p.below().relative(front.getCounterClockWise());
        var second=(Device)l.getBlockEntity(secondPos);
        var secondBlock=(DeviceBlock)second.getBlockState().getBlock();
        var lower=new BlockHitResult(secondPos.getCenter().relative(rear,.5),rear,secondPos,false);
        var upper=new BlockHitResult(back.add(0,.34,0),rear,p,false);
        var source=Guide.item("psu_1").getDefaultInstance();
        fake.setItemInHand(InteractionHand.MAIN_HAND,source);
        Cabinet.toggle(rack);
        rack.use(fake,source,front,.16);
        Cabinet.toggle(rack);
        block.useItemOn(source,state,l,p,fake,InteractionHand.MAIN_HAND,upper);
        h.assertTrue(!source.isEmpty()&&rack.rear[2].isEmpty(),"front and NIC compartment reject PSU");
        var nic=Guide.item("nic_6").getDefaultInstance();
        block.useItemOn(nic,state,l,p,fake,InteractionHand.MAIN_HAND,upper);
        h.assertTrue(!nic.isEmpty()&&ServerRack.tier(rack,3)==2,"second NIC cannot replace the installed NIC");
        rack.recipes.add("minecraft:stick");
        secondBlock.useItemOn(source,second.getBlockState(),l,secondPos,fake,InteractionHand.MAIN_HAND,lower);
        rack.recipes.clear();
        h.assertTrue(source.isEmpty()&&ServerRack.supply(rack)==96,"rear shelf installs missing PSU with door closed during active order");
        h.assertTrue(rack.getBlockState().getValue(ServerRack.HARDWARE)==1&&second.getBlockState().getValue(Cabinet.PSU_INSTALLED),"visual states separate front and rear hardware");
        ServerRack.service(rack);h.assertTrue(rack.running,"combined power enables rack");
        var copy=new Device(p,rack.getBlockState());
        copy.loadWithComponents(rack.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
        h.assertTrue(ServerRack.supply(copy)==96,"both PSUs persisted");
        Cabinet.toggle(rack);
        fake.setPos(p.getCenter());var panel=new Panel(42,fake.getInventory(),rack,false);
        panel.clicked(34,0,ClickType.PICKUP,fake);
        h.assertTrue(ServerRack.supply(rack)==96,"front diagnostic cannot remove a rear PSU");
        Cabinet.toggle(rack);
        fake.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        fake.setShiftKeyDown(true);
        rack.owner=UUID.randomUUID();
        secondBlock.useWithoutItem(second.getBlockState(),l,secondPos,fake,lower);
        h.assertTrue(ServerRack.supply(rack)==96&&fake.getMainHandItem().isEmpty()&&second.module.is(Guide.item("gpu_2")),"rear removal requires owner and never removes front module");
        rack.owner=fake.getUUID();
        rack.recipes.add("minecraft:stick");
        secondBlock.useWithoutItem(second.getBlockState(),l,secondPos,fake,lower);
        h.assertTrue(ServerRack.supply(rack)==96,"active order blocks removal");
        rack.recipes.clear();
        secondBlock.useWithoutItem(second.getBlockState(),l,secondPos,fake,lower);
        h.assertTrue(fake.getMainHandItem().is(Guide.item("psu_1"))&&!second.getBlockState().getValue(Cabinet.PSU_INSTALLED),"rear hit returns only second PSU: hand="+fake.getMainHandItem()+", rear="+rack.rear[2]+", installed="+second.getBlockState().getValue(Cabinet.PSU_INSTALLED)+", port="+Cabinet.netPort(second)+", shift="+fake.isShiftKeyDown()+", formed="+Cabinet.formed(rack));
        fake.setShiftKeyDown(false);fake.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        ServerRack.service(rack);
        h.assertTrue(rack.rear[2].isEmpty()&&!rack.running&&ServerRack.supply(rack)==48,"remove PSU under insufficient supply");
        rack.rear[1]=ItemStack.EMPTY;rack.rear[2]=Guide.item("psu_2").getDefaultInstance();ServerRack.sync(rack);
        ServerRack.service(rack);h.assertTrue(rack.running&&ServerRack.supply(rack)==96,"second slot works independently");
        System.out.println("DUAL_PSU_PASS additive capacity, independent sources, NBT and removal");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void rearHardwareMigration(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,3,2));var registries=l.registryAccess();
        var rack=place(l,p,"server_rack");
        var cpu=Guide.item("cpu_1").getDefaultInstance();
        var ram=Guide.item("ram_3").getDefaultInstance();
        ram.set(DataComponents.CUSTOM_NAME,Component.literal("Memória legada"));
        var gpu=Guide.item("gpu_5").getDefaultInstance();
        var nic=Guide.item("nic_3").getDefaultInstance();
        var psu1=Guide.item("psu_1").getDefaultInstance();
        var psu2=Guide.item("psu_4").getDefaultInstance();
        psu2.set(DataComponents.CUSTOM_NAME,Component.literal("Fonte reserva"));
        var legacy=new CompoundTag();
        var fake=FakePlayerFactory.getMinecraft(l);
        legacy.putUUID("owner",fake.getUUID());
        legacy.put("bay0",cpu.save(registries));
        legacy.put("bay1",ram.save(registries));
        legacy.put("bay2",gpu.save(registries));
        legacy.put("bay3",nic.save(registries));
        legacy.put("bay4",psu1.save(registries));
        legacy.put("bay5",psu2.save(registries));
        rack.loadWithComponents(legacy,registries);Cabinet.refresh(l,p);
        h.assertTrue(rack.module.is(cpu.getItem())&&rack.bays[0].isEmpty()&&rack.bays[3].isEmpty()&&rack.bays[4].isEmpty()&&rack.bays[5].isEmpty(),"legacy rear hardware moved, front preserved");
        h.assertTrue(rack.getBlockState().getValue(ServerRack.HARDWARE)==1&&rack.getBlockState().getValue(ServerRack.REAR_MASK)==7,"legacy block state refreshed from inventory");
        h.assertTrue(rack.recovery.size()==2&&ItemStack.matches(rack.recovery.get(0),ram)&&ItemStack.matches(rack.recovery.get(1),gpu)
            &&rack.bays[1].isEmpty()&&rack.bays[2].isEmpty()&&ServerRack.capacity(rack)==0&&ServerRack.draw(rack)==44,"legacy RAM/GPU are recoverable once and grant no resources");
        var migrated=rack.saveWithoutMetadata(registries);
        h.assertTrue(migrated.getBoolean("rearHardware")&&!migrated.contains("bay3")&&!migrated.contains("bay4")&&!migrated.contains("bay5"),"migration leaves no duplicate bay data");
        var copy=new Device(p,rack.getBlockState());copy.loadWithComponents(migrated,registries);
        h.assertTrue(ItemStack.matches(copy.rear[0],nic)&&ItemStack.matches(copy.rear[1],psu1)&&ItemStack.matches(copy.rear[2],psu2),"rear items and custom name survive reload");
        h.assertTrue(copy.recovery.size()==2&&ItemStack.matches(copy.recovery.get(0),ram)&&ItemStack.matches(copy.recovery.get(1),gpu),"pending recovery survives save and reload");
        fake.setPos(p.getCenter());
        var panel=new Panel(43,fake.getInventory(),rack,false,false);
        panel.clicked(40,0,ClickType.PICKUP,fake);
        h.assertTrue(rack.recovery.size()==1&&fake.getInventory().findSlotMatchingItem(ram)>=0,"offline rear panel returns the exact RAM");
        panel.clicked(40,0,ClickType.PICKUP,fake);
        panel.clicked(40,0,ClickType.PICKUP,fake);
        copy.loadWithComponents(rack.saveWithoutMetadata(registries),registries);
        h.assertTrue(rack.recovery.isEmpty()&&copy.recovery.isEmpty()&&fake.getInventory().findSlotMatchingItem(gpu)>=0,"claimed hardware never returns after reload");
        fake.getInventory().removeItem(fake.getInventory().findSlotMatchingItem(ram),1);
        fake.getInventory().removeItem(fake.getInventory().findSlotMatchingItem(gpu),1);
        var other=Items.DIAMOND.getDefaultInstance();
        legacy.put("bay3",other.save(registries));
        legacy.remove("bay4");legacy.remove("bay5");
        copy.loadWithComponents(legacy,registries);
        h.assertTrue(copy.rear[0].isEmpty()&&copy.rear[1].isEmpty()&&copy.rear[2].isEmpty()&&ItemStack.matches(copy.bays[3],other),"non-hardware legacy bays retained");
        copy.bays[4]=psu1;
        var emptyRear=copy.saveWithoutMetadata(registries);
        copy.loadWithComponents(emptyRear,registries);
        h.assertTrue(emptyRear.getBoolean("rearHardware")&&copy.rear[1].isEmpty()&&ItemStack.matches(copy.bays[4],psu1),"empty rear format does not migrate again");
        rack.module=ItemStack.EMPTY;
        var storage=Storage.get(l);
        var disk=storage.insert(rack,7,Nexus.DISKS.getFirst().get().getDefaultInstance());
        h.assertTrue(disk!=null,"mount identified SSD");
        disk.put(Storage.encode(new ItemStack(Items.DIAMOND,2),l));
        var diskId=Storage.id(rack.bays[7]);
        legacy.remove("bay3");legacy.put("bay7",rack.bays[7].save(registries));legacy.putUUID("identity",rack.identity);
        rack.loadWithComponents(legacy,registries);
        h.assertTrue(rack.module.isEmpty()&&rack.recovery.size()==3&&diskId.equals(Storage.id(rack.bays[7]))
            &&storage.mounted(rack,7)==disk&&disk.total()==2,"legacy SSD wins over hardware and keeps identity and contents");
        rack.loadWithComponents(rack.saveWithoutMetadata(registries),registries);
        h.assertTrue(rack.module.isEmpty()&&rack.recovery.size()==3&&storage.mounted(rack,7)==disk,"mixed save migrates once");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void dataSwitch(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2)).above(9);
        var rack=place(l,p,"server_rack",Direction.SOUTH);completeRack(rack);populate(rack,2);place(l,p.below().north(),"heat_sink");
        ServerRack.service(rack);
        var sw=place(l,p.north(),"data_switch");
        l.setBlockAndUpdate(sw.getBlockPos(),sw.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
        var cable=place(l,p.north(2),"cable_copper");
        var ends=new java.util.ArrayList<Device>();
        for(var side:Direction.values())if(side!=Direction.SOUTH)ends.add(place(l,p.north(2).relative(side),"drive"));
        var g=Grid.scan(rack);
        h.assertTrue(g.capacity==64 && g.used==7 && g.loads.getOrDefault(cable,0)==4 && g.loads.getOrDefault(sw,0)==4,"switch limit "+g.reason(sw));
        for(var d:ends)l.removeBlock(d.getBlockPos(),false);
        var sw2=place(l,p.north(3),"data_switch");var out=place(l,p.north(4),"terminal");
        h.assertTrue(!Grid.scan(out).online(out),"daisy chain");
        l.removeBlock(sw2.getBlockPos(),false);place(l,p.north(3),"cable_cat6");
        h.assertTrue(Grid.scan(out).online(out),"restored");
        l.setBlockAndUpdate(sw.getBlockPos(),sw.getBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        Grid.invalidate();
        h.assertTrue(!Grid.scan(out).online(out),"reverse DATA");
        for(int i=0;i<=4;i++)l.removeBlock(p.north(i),false);l.removeBlock(p.below(),false);
        System.out.println("INFRA DATA 4/4, no cascade, reconnect, wrong input passed");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void cluster(GameTestHelper h){
        var l=h.getLevel();var c=h.absolutePos(new BlockPos(2,2,2)).above(14);
        var hub=place(l,c,"link_hub");
        var servers=new java.util.ArrayList<Device>();
        var drives=new java.util.ArrayList<Device>();
        for(var dir:Direction.Plane.HORIZONTAL){
            for(int i=1;i<=4;i++)place(l,c.relative(dir,i),"cable_fiber");
            var p=c.relative(dir,4).above(2);
            var rack=place(l,p,"server_rack",dir);
            completeRack(rack);
            // A dedicated shelf cannot turn into an independent DATA drive when the rack is removed.
            place(l,p.below(),"storage_shelf",dir);
            populate(rack,6);servers.add(rack);
            var coolingPos=p.below().relative(dir.getOpposite());
            var right=dir.getCounterClockWise();
            var cold=place(l,coolingPos,"chiller");charge(cold,ThermalFluids.MIX,1000);
            place(l,coolingPos.relative(right),"pump");place(l,coolingPos.relative(right).above(),"radiator");place(l,coolingPos.above(),"coolant_pipe");
            ServerRack.service(rack);
            var drive=place(l,p.above(),"drive");drives.add(drive);
            Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
            checkLinkAndFe(h,rack,c.relative(dir,4),right);
        }
        var g=Grid.scan(hub);
        h.assertTrue(g.capacity==8192 && g.used==16 && g.disks().size()==4,"cluster "+g.error+" "+g.capacity+" "+g.used);
        servers.getFirst().module=ItemStack.EMPTY;ServerRack.sync(servers.getFirst());
        g=Grid.scan(hub);
        h.assertTrue(g.capacity==6144 && g.disks().size()==3,"degraded");
        populate(servers.getFirst(),6);ServerRack.service(servers.getFirst());
        h.assertTrue(Grid.scan(hub).capacity==8192,"hot return");
        place(l,c.east(),"cable_copper");h.assertTrue(Grid.scan(hub).controller==null,"LINK copper");
        place(l,c.east(),"cable_fiber");place(l,c.east().above(),"cable_cat6");
        h.assertTrue(Grid.scan(hub).controller==null,"branched LINK");
        l.removeBlock(c.east().above(),false);
        h.assertTrue(Grid.scan(hub).capacity==8192,"restored LINK");
        var removed=servers.getFirst();
        var front=removed.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        l.removeBlock(Cabinet.linkNeighbor(removed).getBlockPos().relative(front.getCounterClockWise()),false);
        l.removeBlock(removed.getBlockPos(),false);
        var survivors=Grid.scan(hub);
        h.assertTrue(survivors.capacity==6144 && survivors.disks().size()==3,"detached server: "+survivors.error+", capacity="+survivors.capacity+", disks="+survivors.disks().size());
        System.out.println("INFRA detached physical rack, 6144 surviving channels and 3 drives");
        for(var dir:Direction.Plane.HORIZONTAL){
            for(int i=1;i<=4;i++)l.removeBlock(c.relative(dir,i),false);
            l.removeBlock(c.relative(dir,4).relative(dir.getCounterClockWise()),false);
            for(int i=3;i<=4;i++)for(int y=1;y<=3;y++)for(int col=0;col<=1;col++)
                l.removeBlock(c.relative(dir,i).above(y).relative(dir.getCounterClockWise(),col),false);
        }
        l.removeBlock(c,false);
        System.out.println("INFRA cluster 4 racks 8192 -> 6144 -> 8192, 4 drives, LINK isolation passed");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1",timeoutTicks=750)
    public static void optionalChemical(GameTestHelper h){
        if(!Reservoir.mek()){h.succeed();return;}
        ChemSmoke.infuser(h);
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void energy(GameTestHelper h){
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(2,2,2));
        var cable=new Device[64];
        for(int i=0;i<=65;i++){
            var pos=base.above(i);
            level.setBlockAndUpdate(pos,Nexus.DEVICES.get(i==0?"controller":i==65?"generator":"cable_copper").get().defaultBlockState());
            if(i>0 && i<=64)cable[i-1]=(Device)level.getBlockEntity(pos);
        }
        var generator=(Device)level.getBlockEntity(base.above(65));
        var controller=(Device)level.getBlockEntity(base);
        h.assertTrue(generator.energy.receiveEnergy(100,false)==0,"no cards");
        for(int i=0;i<64;i++)cable[i].module=Guide.item("energy_card_4").getDefaultInstance();
        for(int i=1;i<=4;i++){
            var d=cable[16*i-1];
            d.module=Guide.item("energy_card_"+i).getDefaultInstance();
            h.assertTrue(d.energy.receiveEnergy(4000000,true)==new int[]{3200,51200,409600,3276800}[i-1],"tier "+i);
            d.module=Guide.item("energy_card_4").getDefaultInstance();
        }
        cable[15].module=Guide.item("energy_card_1").getDefaultInstance();
        var port=cable[63].energy;
        for(int i=0;i<1000;i++)port.receiveEnergy(100,true);
        long a=System.nanoTime();
        for(int i=0;i<10000;i++)port.receiveEnergy(100,true);
        long b=System.nanoTime();
        for(int i=0;i<100;i++)port.discover(false);
        long c=System.nanoTime();
        System.out.println("ROUTE_BENCH 64 cables, cached simulation us="+(b-a)/10000000.0+" discovery us="+(c-b)/100000.0);
        h.assertTrue(controller.power.getEnergyStored()==0 && port.receiveEnergy(4000000,false)==3200 && cable[20].energy.receiveEnergy(100,false)==0,"shared limit");
        cable[10].module=ItemStack.EMPTY;
        h.assertTrue(cable[12].energy.receiveEnergy(100,false)==0,"missing cable card");
        for(int i=65;i>=0;i--)level.removeBlock(base.above(i),false);
        System.out.println("ENERGY_PASS all tiers, shared limit, missing card");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void simulator(GameTestHelper h){
        h.assertTrue(RequestAmount.extra("=32",12)==20 && RequestAmount.extra("=32",37)==0
                && RequestAmount.extra("32",12)==32 && RequestAmount.requested("3*64/2")==96
                && RequestAmount.requested("(3+1)*2")==8,"number expressions");
        for(String invalid:new String[]{"","0","-2","1/0","1/2","99999999","3+","==42"})
            h.assertTrue(RequestAmount.requested(invalid)==-1,"invalid amount "+invalid);
        var d=new CraftDemo();
        d.quantity=4;
        var original=new java.util.LinkedHashMap<>(d.stock);
        h.assertTrue(d.preview().missing().get(Items.DIAMOND)==2 && !d.start() &&
                d.stock.equals(original) && d.saved.isEmpty() && d.blanks==6,"missing diamonds");
        d.quantity=1;
        h.assertTrue(!d.start() && d.encode() && !d.active() && d.stock.equals(original),"separate encoding");
        h.assertTrue(d.start() && !d.start() && d.saved.size()==3 && d.blanks==3,"one request, three patterns");
        d.paused=true;
        for(int i=0;i<120;i++)d.tick();
        h.assertTrue(d.stock.equals(original) && d.completed==0,"paused");
        d.paused=false;
        for(int i=0;i<150;i++)d.tick();
        h.assertTrue(d.stock.get(Items.DIAMOND_SWORD)==1 && d.stock.get(Items.OAK_PLANKS)==2 &&
                d.stock.get(Items.STICK)==3 && d.stock.get(Items.DIAMOND)==4,"sword balance");
        h.assertTrue(d.preview().steps().size()==1 && d.preview().fresh().isEmpty(),"reuse leftovers");
        var oak=d.book.get(Items.STICK);
        var draft=new PatternDraft(d,oak);
        draft.next();
        h.assertTrue(draft.canReplace() && draft.replace() && d.blanks==3 && !d.saved.contains(oak),"replace in place");
        h.assertTrue(d.history.getFirst().steps().get(1).recipe().equals(oak),"historical recipe preserved");
        var other=new PatternDraft(d,d.book.get(Items.STICK));
        other.next();
        h.assertTrue(other.apply(true) && d.saved.contains(oak) && d.blanks==2 && d.saved.size()==4,"new variant");
        h.assertTrue(other.apply(true) && d.blanks==2 && !d.active(),"saved recipe reuse");
        var iron=new PatternDraft(d,d.book.get(Items.IRON_INGOT));
        iron.next();
        h.assertTrue(iron.match().blast() && iron.apply(true),"smelting option");
        System.out.println("NEXUS_GAME_PASS encoding separate from orders, replace, alternatives, historical receipt, blast furnace");
        d=new CraftDemo();
        d.wood(true);
        d.encode();d.start();
        for(int i=0;i<38;i++)d.tick();
        d.cancel();
        for(int i=0;i<200;i++)d.tick();
        h.assertTrue(d.stock.get(Items.BIRCH_LOG)==3 && d.stock.get(Items.BIRCH_PLANKS)==4 &&
                !d.stock.containsKey(Items.STICK) && d.saved.size()==3,"birch and cancel");
        d=new CraftDemo();
        d.product=2;
        d.blanks=1;
        h.assertTrue(d.encode() && d.start() && d.bag==0 && d.blanks==0,"blank pattern fallback");
        for(int i=0;i<330;i++)d.tick();
        h.assertTrue(d.stock.get(CraftDemo.SSD)==1 && d.stock.get(Items.COAL)==2 && d.heat==6 &&
                d.stock.equals(d.current.result()),"SSD production matches preview");
        d.product=1;
        h.assertTrue(!d.start() && d.preview().missing().containsKey(CraftDemo.BLANK),"missing patterns");
        System.out.println("NEXUS_GAME_PASS simulation, missing stock, repeat orders, alternative recipe, cancel, pause, furnace, pattern sources");
        h.succeed();
    }
    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void drive(GameTestHelper h){
        var level=h.getLevel();
        var pages=new java.util.HashSet<>(Guide.keys());
        h.assertTrue(pages.size()==145 && Guide.keys().size()==145 && pages.size()+1==Nexus.ITEMS.getEntries().size(),"manual catalog");
        var results=new java.util.HashSet<String>();
        for(var recipe:level.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING))
            results.add(Guide.key(recipe.value().getResultItem(level.registryAccess()).getItem()));
        for(String id:pages)h.assertTrue(Guide.item(id)!=Items.AIR && (results.contains(id) || Guide.beyondBench(id) || id.equals("storage_shelf") || id.equals("storage_rack") || java.util.Set.of("demin_water","coolant","pg_concentrate").contains(id) || id.equals("encoded_pattern"))
            && !Guide.description(id).isEmpty(),"guide "+id);
        System.out.println("NEXUS_GAME_PASS guide and tab catalog: 131 entries, 120 craftable entries, 3 process fluids and encoded pattern");
        var p=FakePlayerFactory.getMinecraft(level);
        var pos=h.absolutePos(new BlockPos(2,2,2));
        p.setPos(pos.getCenter());
        level.setBlockAndUpdate(pos,Nexus.DEVICES.get("drive").get().defaultBlockState());
        var device=(Device)level.getBlockEntity(pos);
        device.owner=p.getUUID();
        var data=Storage.get(level);
        ItemStack disk=Nexus.DISKS.get(0).get().getDefaultInstance();
        var a=data.insert(device,0,disk);
        var b=data.insert(device,1,Nexus.DISKS.get(0).get().getDefaultInstance());
        h.assertTrue(a!=null && b!=null,"mount");
        h.assertTrue(data.insert(device,2,device.bays[0].copy())==null,"duplicate blocked");
        var item=Items.DIAMOND.getDefaultInstance();
        var unique=Items.DIAMOND_SWORD.getDefaultInstance();
        unique.set(DataComponents.CUSTOM_NAME,Component.literal("Nexus 01"));
        var e=Storage.encode(item,level);
        e.count=8120;b.put(e);
        e.count=64;a.put(e);
        a.put(Storage.encode(unique,level));
        var stale=data.preview(a,b);
        h.assertTrue(stale.moved()==8 && stale.left()==57,"partial preview");
        b.take(b.find(item),8);
        h.assertTrue(!data.confirm(a,b,stale),"stale preview");
        var menu=new Panel(1,p.getInventory(),device,false);
        p.containerMenu=menu;
        for(int slot:new int[]{0,1,30,32})menu.clicked(slot,0,ClickType.PICKUP,p);
        h.assertTrue(a.total()==65 && b.total()==8112,"cancel must not transfer");
        for(int slot:new int[]{0,1,32})menu.clicked(slot,0,ClickType.PICKUP,p);
        h.assertTrue(b.total()==8128 && a.total()==49,"panel move");
        h.assertTrue(data.preview(a,b).moved()==0,"full");
        var c=data.insert(device,2,Nexus.DISKS.get(1).get().getDefaultInstance());
        h.assertTrue(Reservoir.install(device,3,Reservoir.ssd(false).getDefaultInstance()),"install specialized SSD");
        var stalePanel=new Panel(3,p.getInventory(),device,false);
        p.containerMenu=stalePanel;
        data.eject(device,3);
        h.assertTrue(Reservoir.install(device,3,Reservoir.ssd(true).getDefaultInstance()),"replace specialized SSD");
        var replacement=device.bays[3];
        stalePanel.clicked(3,0,ClickType.QUICK_MOVE,p);
        h.assertTrue(device.bays[3]==replacement,"stale SSD menu preserves replacement");
        data.eject(device,3);
        p.containerMenu=menu;
        menu.broadcastChanges();
        var all=data.preview(a,c);
        h.assertTrue(data.confirm(a,c,all) && !data.confirm(a,c,all),"replay");
        h.assertTrue(a.total()==0 && c.total()==49 && c.find(unique)!=null,"components");
        var reloaded=Storage.load(data.save(new CompoundTag(),level.registryAccess()),level.registryAccess());
        h.assertTrue(reloaded.disks.get(c.id).find(unique)!=null && reloaded.disks.get(b.id).total()==8128,"saved data");
        try {
            var file=java.nio.file.Files.createTempFile("nexus-test-", ".dat");
            try {
                reloaded.setDirty();
                reloaded.save(file.toFile(),level.registryAccess());
                var root=net.minecraft.nbt.NbtIo.readCompressed(file,net.minecraft.nbt.NbtAccounter.create(268435456)).getCompound("data");
                var restored=Storage.load(root,level.registryAccess());
                h.assertTrue(!reloaded.isDirty() && restored.disks.get(c.id).find(unique)!=null
                    && restored.disks.get(b.id).total()==8128,"compressed save");
                reloaded.setDirty();
                reloaded.save(file.toFile(),level.registryAccess());
                var prior=file.resolveSibling(file.getFileName()+".previous");
                try{
                    var old=net.minecraft.nbt.NbtIo.readCompressed(prior,net.minecraft.nbt.NbtAccounter.create(268435456)).getCompound("data");
                    h.assertTrue(Storage.load(old,level.registryAccess()).disks.get(b.id).total()==8128,"previous snapshot");
                }finally{java.nio.file.Files.deleteIfExists(prior);}
                root.remove("disks");
                try { Storage.load(root,level.registryAccess()); h.fail("missing disks accepted"); }
                catch(IllegalStateException expected){}
                var bytes=java.nio.file.Files.readAllBytes(file);
                var blocked=Storage.missing(file);
                blocked.setDirty();
                blocked.save(file.toFile(),level.registryAccess());
                h.assertTrue(blocked.locked && java.util.Arrays.equals(bytes,java.nio.file.Files.readAllBytes(file)),"overwrite protection");
                System.out.println("NEXUS_GAME_PASS compressed file, schema rejection, overwrite protection");
            } finally {java.nio.file.Files.deleteIfExists(file);}
        } catch(java.io.IOException ex){throw new java.io.UncheckedIOException(ex);}
        var detached=data.eject(device,2);
        h.assertTrue(data.insert(device,3,detached)==c,"portable");
        h.assertTrue(!data.dismantle(device,3,c.id),"non-empty dismantle blocked");
        var copy=device.bays[0].copy();
        h.assertTrue(data.dismantle(device,0,a.id) && data.insert(device,0,copy)==null,"retired identity");
        var full=data.insert(device,4,Nexus.DISKS.get(0).get().getDefaultInstance());
        for(int i=0;i<63;i++){
            var variant=Items.IRON_SWORD.getDefaultInstance();
            variant.set(DataComponents.CUSTOM_NAME,Component.literal("Lâmina "+i));
            full.put(Storage.encode(variant,level));
        }
        var duplicate=full.entries.getFirst().sample;
        c.put(Storage.encode(duplicate,level));
        var partial=data.preview(c,full);
        h.assertTrue(partial.moved()==1 && partial.left()==49 && data.confirm(c,full,partial),"63 types");
        h.assertTrue(full.entries.size()==63 && full.find(duplicate).count==2 && c.total()==49,"type preservation");
        var big=data.insert(device,5,Nexus.DISKS.get(9).get().getDefaultInstance());
        var dest=data.insert(device,6,Nexus.DISKS.get(9).get().getDefaultInstance());
        long maximum=big.fit(item,Long.MAX_VALUE);
        e.count=maximum;
        h.assertTrue(big.put(e)==maximum && maximum>2_000_000_000L,"large balance");
        menu=new Panel(2,p.getInventory(),device,false);
        p.containerMenu=menu;
        for(int slot:new int[]{5,6,32})menu.clicked(slot,0,ClickType.PICKUP,p);
        h.assertTrue(big.total()==0 && dest.total()==maximum && dest.bytes()==dest.policy.capacity(),"256M move");
        System.out.println("NEXUS_GAME_PASS cancellation and 256M panel move: "+maximum);
        p.containerMenu=p.inventoryMenu;
        System.out.println("NEXUS_GAME_PASS drive preview, partial, full, stale, duplicate, components, NBT, remount");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1")
    public static void peripherals(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        UUID owner=UUID.randomUUID();
        String[] names={"controller","cable_copper","drive","importer","exporter","terminal"};
        Device[] parts=new Device[names.length];
        BlockPos[] coordinates={pos.west(),pos,pos.east(),pos.south(),pos.north(),pos.above()};
        // The fixture sets raw states without a placement context. Add neighbors after the cable.
        for(int i:new int[]{1,0,2,3,4,5}){
            level.setBlockAndUpdate(coordinates[i],Nexus.DEVICES.get(names[i]).get().defaultBlockState());
            parts[i]=(Device)level.getBlockEntity(coordinates[i]);parts[i].owner=owner;
        }
        parts[0].activeUntil=level.getGameTime()+10;
        h.assertTrue(Cable.parts(Cable.layout(level,pos,level.getBlockState(pos))).stream().anyMatch(q->q.model().equals("west_plug")),"controller plug");
        var cp=pos.above(4);
        level.setBlockAndUpdate(cp.below(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var wire=Nexus.DEVICES.get("cable_cat6").get().defaultBlockState();
        level.setBlockAndUpdate(cp,wire);
        level.setBlockAndUpdate(cp.below(),net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(cp.east(),wire);
        var state=level.getBlockState(cp);
        h.assertTrue(state.getValue(Cable.MOUNT)==Cable.Mount.FLOOR &&
                state.getValue(Cable.ENDS.get(Direction.EAST)),"line and shoe");
        level.setBlockAndUpdate(cp.east().north(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        h.assertTrue(level.getBlockState(cp.east()).getValue(Cable.MOUNT)==Cable.Mount.NORTH,"wall mount");
        h.assertTrue(Cable.parts(Cable.layout(level,cp,state)).stream().anyMatch(q->q.model().equals("link_up")),"floor to wall");
        level.setBlockAndUpdate(cp.north(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        h.assertTrue(Cable.choose(level,cp,Direction.NORTH)==Cable.Mount.NORTH,"prefer clicked wall");
        level.removeBlock(cp.below(),false);
        h.assertTrue(level.getBlockState(cp).getValue(Cable.MOUNT)==Cable.Mount.NORTH,"fallback to wall");
        System.out.println("NEXUS_GAME_PASS floor, wall, clicked preference, bridge and support removal");
        var player=FakePlayerFactory.getMinecraft(level);
        Device wireDevice=(Device)level.getBlockEntity(cp);
        wireDevice.owner=player.getUUID();
        for(var dye:DyeColor.values()){
            wireDevice.use(player,new ItemStack(DyeItem.byColor(dye)),Direction.NORTH);
            h.assertTrue(wireDevice.paint==(dye.getTextureDiffuseColor()|0xff000000),"dye "+dye);
        }
        level.removeBlock(cp.east(),false);
        h.assertTrue(!level.getBlockState(cp).getValue(Cable.ENDS.get(Direction.EAST)),"unplug");
        System.out.println("NEXUS_GAME_PASS cable socket, support, line, 16 dyes, disconnect");
        var disk=Storage.get(level).insert(parts[2],0,Nexus.DISKS.get(0).get().getDefaultInstance());
        for(int i=3;i<=4;i++){
            level.setBlockAndUpdate(coordinates[i].below(),net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
            parts[i].face=Direction.DOWN;
        }
        parts[4].filters[0]=Items.IRON_INGOT.getDefaultInstance();
        var grid=Grid.scan(parts[5]);
        h.assertTrue(grid.online(parts[5]) && grid.used==4 && grid.loads.get(parts[1])==4,"copper full");
        var input=grid.handler(parts[3]);var output=grid.handler(parts[4]);
        for(int k=0;k<5;k++){
            int amount=new int[]{1,8,32,64,96}[k];
            for(int j=3;j<=4;j++)if(k>0)parts[j].upgrades[k-1]=Guide.item("acceleration_card").getDefaultInstance();
            input.insertItem(0,new ItemStack(Items.IRON_INGOT,64),false);
            input.insertItem(1,new ItemStack(Items.IRON_INGOT,64),false);
            grid.automate();parts[3].filters[0]=Items.DIAMOND.getDefaultInstance();grid.automate();parts[3].filters[0]=ItemStack.EMPTY;int moved=output.extractItem(0,64,false).getCount()+output.extractItem(1,64,false).getCount();
            h.assertTrue(moved==amount && disk.total()==0,"card rate "+amount+" got "+moved);
            input.extractItem(0,64,false);input.extractItem(1,64,false);
        }
        System.out.println("CARDS_PASS 1 8 32 64 96 import and export");
        input.insertItem(0,new ItemStack(Items.IRON_INGOT,8),false);
        for(int i=0;i<3;i++)grid.automate();
        h.assertTrue(input.getStackInSlot(0).isEmpty() && output.getStackInSlot(0).getCount()==8 && disk.total()==0,"barrels");
        var bus=parts[3];
        for(int k=0;k<4;k++)bus.upgrades[k]=Guide.item("capacity_card").getDefaultInstance();
        for(int k=0;k<80;k++)bus.filters[k]=Items.DIAMOND.getDefaultInstance();
        bus.filters[80]=Items.IRON_INGOT.getDefaultInstance();bus.nextFilter=0;
        input.insertItem(0,new ItemStack(Items.IRON_INGOT,2),false);
        for(int k=0;k<8;k++)grid.automate();
        h.assertTrue(input.getStackInSlot(0).getCount()==2 && bus.nextFilter==72,"bounded filter scans");
        grid.automate();
        h.assertTrue(input.getStackInSlot(0).getCount()==1 && bus.nextFilter==0,"81st filter");
        grid.automate();
        h.assertTrue(output.getStackInSlot(0).getCount()==9 && disk.total()==0,"filter output");
        System.out.println("CAPACITY_PASS 81 filters, bounded scans and rotation");
        parts[3].module=new ItemStack(Items.GOLD_INGOT,3);
        level.removeBlock(coordinates[3],false);
        var saved=Storage.get(level);
        h.assertTrue(saved.pending(owner)==1,"recovery");
        var orphan=saved.retained(owner).getFirst();
        var current=Grid.scan(parts[5]);
        h.assertTrue(saved.recover(owner,orphan,current)==3 && saved.recover(owner,orphan,current)==0,"recover only once");
        h.assertTrue(disk.total()==3 && saved.pending(owner)==0,"recovered saldo");
        level.removeBlock(pos,false);
        h.assertTrue(!Grid.scan(parts[5]).online(parts[5]),"disconnect");
        System.out.println("NEXUS_GAME_PASS copper, barrels, recovery, disconnect");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="village/plains/houses/plains_small_house_1",timeoutTicks=360)
    public static void craft(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        var id=FakePlayerFactory.getMinecraft(level).getUUID();
        String[] types={"controller","drive","terminal","patterns","provider","fabricator","mini_rack","generator"};
        BlockPos[] coords={pos,pos.east(),pos.north(),pos.south(),pos.above(),pos.above(2),pos.west(),pos.below()};
        Device[] dev=new Device[types.length];
        for(int i=0;i<types.length;i++){
            level.setBlockAndUpdate(coords[i],Nexus.DEVICES.get(types[i]).get().defaultBlockState());
            dev[i]=(Device)level.getBlockEntity(coords[i]);dev[i].owner=id;
        }
        dev[7].fuel=10000;
        dev[6].module=Nexus.ITEMS_REF.get("compute_basic").get().getDefaultInstance();
        var disk=Storage.get(level).insert(dev[1],0,Nexus.DISKS.get(0).get().getDefaultInstance());
        disk.put(Storage.encode(Items.OAK_LOG.getDefaultInstance(),level));
        dev[0].activeUntil=level.getGameTime()+9;
        var initial=Grid.scan(dev[2]);
        var drive=dev[1];
        h.assertTrue(Reservoir.install(drive,1,Reservoir.ssd(false).getDefaultInstance()) &&
            Reservoir.install(drive,2,Reservoir.ssd(true).getDefaultInstance()),"specialized installation");
        var ports=Reservoir.ports(initial,"");
        h.assertTrue(ports.size()==2 && !ports.get(0).chemical() && ports.get(1).chemical(),"separate ports");
        var water=Items.WATER_BUCKET.getDefaultInstance();
        h.assertTrue(Reservoir.exchange(ports.get(1),water,false).isEmpty(),"chemical SSD rejects water");
        var empty=Reservoir.exchange(ports.get(0),water,false);
        h.assertTrue(empty.is(Items.BUCKET) && Reservoir.fluid(drive.bays[1]).getFluidInTank(0).getAmount()==1000,"fluid fill");
        h.assertTrue(Reservoir.exchange(Reservoir.ports(initial,"").getFirst(),Items.LAVA_BUCKET.getDefaultInstance(),false).isEmpty(),"mix rejected");
        var saved=Storage.get(level).eject(drive,1);
        var restored=ItemStack.parseOptional(level.registryAccess(),(net.minecraft.nbt.CompoundTag)saved.save(level.registryAccess()));
        h.assertTrue(Reservoir.install(drive,1,restored) && !ports.get(0).valid(),"remount and stale port");
        var inputBus=new Device(coords[0].north(3),Nexus.DEVICES.get("importer").get().defaultBlockState());
        var outputBus=new Device(coords[0].north(4),Nexus.DEVICES.get("exporter").get().defaultBlockState());
        var tank=new net.neoforged.neoforge.fluids.capability.templates.FluidTank(4000);
        ResourceBus.sample(outputBus,water,true);
        h.assertTrue(!ResourceBus.moveFluid(initial,outputBus,tank)&&tank.isEmpty(),"no card no transfer");
        for(var bus:java.util.List.of(inputBus,outputBus))bus.upgrades[4]=Guide.item("fluid_card").getDefaultInstance();
        h.assertTrue(ResourceBus.sample(outputBus,water,true) && ResourceBus.moveFluid(initial,outputBus,tank)
            && tank.getFluidAmount()==1000,"filtered fluid export");
        ResourceBus.sample(inputBus,Items.LAVA_BUCKET.getDefaultInstance(),true);
        h.assertTrue(!ResourceBus.moveFluid(initial,inputBus,tank) && tank.getFluidAmount()==1000,"filter blocks water");
        h.assertTrue(ResourceBus.sample(inputBus,water,true) && ResourceBus.moveFluid(initial,inputBus,tank)
            && tank.getFluidAmount()==0,"filtered fluid import");
        System.out.println("FLUID_BUS_PASS filtered export, mismatch, import");
        if(Reservoir.mek())ChemSmoke.check(drive,level,initial,inputBus,outputBus);
        h.assertTrue(Reservoir.exchange(Reservoir.ports(initial,"").getFirst(),empty,true).is(Items.WATER_BUCKET),"fluid return");
        Storage.get(level).eject(drive,1);Storage.get(level).eject(drive,2);
        drive.module=Reservoir.cell().getDefaultInstance();
        drive.module.set(Reservoir.CONTENT.get(),saved.get(Reservoir.CONTENT.get()));
        var legacy=Reservoir.ports(initial,"").getFirst();
        h.assertTrue(Reservoir.exchange(legacy,water,false).isEmpty() && Reservoir.exchange(legacy,empty,true).is(Items.WATER_BUCKET),"legacy withdraw only");
        drive.module=ItemStack.EMPTY;
        System.out.println("RESERVOIR_PASS fill, no mixing, reload, drain");
        for(String key:java.util.List.of("minecraft:stone_slab_from_stone_stonecutting","minecraft:netherite_sword_smithing")){
            var r=Manufacturing.recipe(initial,key);
            h.assertTrue(r!=null && TerminalMenu.supports(TerminalMenu.PATTERNS,r),"missing "+key);
            var old=disk.entries;
            disk.entries=new java.util.ArrayList<>();
            for(var component:Manufacturing.inputs(r))disk.put(Storage.encode(component.getItems()[0].copyWithCount(1),level));
            h.assertTrue(Manufacturing.craft(initial,key) && disk.find(r.getResultItem(level.registryAccess()))!=null,"output "+key);
            disk.entries=old;
        }
        var barrelPos=coords[4].east();
        level.setBlockAndUpdate(barrelPos,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        var bin=(net.minecraft.world.level.block.entity.BarrelBlockEntity)level.getBlockEntity(barrelPos);
        var code=MachinePattern.encode(new ItemStack[]{Items.OAK_LOG.getDefaultInstance()},Items.STICK.getDefaultInstance());
        var task=MachinePattern.decode(code);
        dev[4].recipes.add(code);
        h.assertTrue(!Manufacturing.craft(initial,code) && !task.step(initial,dev[6],code) && bin.getItem(0).is(Items.OAK_LOG),"physical send");
        h.assertTrue(!task.step(initial,dev[6],code) && disk.find(Items.STICK.getDefaultInstance())==null,"no simulated product");
        bin.setItem(0,Items.STICK.getDefaultInstance());
        h.assertTrue(task.step(initial,dev[6],code) && bin.isEmpty() && disk.find(Items.STICK.getDefaultInstance())!=null,"physical return");
        dev[4].recipes.clear();level.removeBlock(barrelPos,false);
        disk.entries.clear();disk.put(Storage.encode(Items.OAK_LOG.getDefaultInstance(),level));
        System.out.println("MODES_PASS stonecutting, smithing and physical processing");
        disk.put(Storage.encode(Nexus.ITEMS_REF.get("blank_pattern").get().getDefaultInstance(),level));
        var player=FakePlayerFactory.getMinecraft(level);
        h.assertTrue(Manufacturing.matches(initial,Items.OAK_PLANKS.getDefaultInstance()).contains("minecraft:oak_planks"),"recipe choice");
        var viewer=new ViewerMenu(1,player.getInventory(),dev[3]);
        var key=net.minecraft.resources.ResourceLocation.parse("minecraft:oak_planks");
        var selected=level.getRecipeManager().byKey(key).orElseThrow();
        h.assertTrue(viewer.accept(selected,false) && viewer.pending==null,"viewer dry run");
        h.assertTrue(viewer.accept(selected,true) && viewer.pending.item()==Items.OAK_PLANKS &&
            viewer.pending.yieldCount()==4 && disk.total()==2 && dev[4].recipes.isEmpty(),"ghost only");
        dev[3].owner=UUID.randomUUID();
        h.assertTrue(!viewer.save(player,key).startsWith("Gravado"),"viewer wrong owner");
        var prior=player.position();
        player.setPos(coords[3].getCenter());
        for(var node:dev)node.owner=player.getUUID();
        var result=viewer.save(player,key);h.assertTrue(result.startsWith("Gravado"),"viewer save "+result);
        h.assertTrue(!viewer.save(player,key).startsWith("Gravado"),"viewer duplicate");
        for(var node:dev)node.owner=id;
        player.setPos(prior);
        System.out.println("NEXUS_GAME_PASS viewer preview, ownership, explicit save, duplicate");
        h.assertTrue(dev[4].recipes.size()==1 && disk.total()==1,"encode from SSD");
        player.setPos(coords[2].getCenter());
        var real=new TerminalMenu(2,player.getInventory(),dev[2],false);
        h.assertTrue(real.amount(0)==1 && real.craftable(1),"terminal SSD and recipes");
        var command=new TerminalAction(2,real.val(TerminalMenu.REV),"order",1,"4");
        real.act(command);
        h.assertTrue(dev[6].recipes.size()==1 && real.val(TerminalMenu.TAB)==TerminalMenu.QUEUE,"four planks one execution");
        real.act(new TerminalAction(2,command.revision(),"cancel",0,""));
        h.assertTrue(dev[6].recipes.size()==1,"stale actions ignored");
        real.act(new TerminalAction(2,real.val(TerminalMenu.REV),"pause",0,""));
        h.assertTrue(dev[6].paused,"pause real rack");
        real.act(new TerminalAction(2,real.val(TerminalMenu.REV),"pause",0,""));
        h.assertTrue(!dev[6].paused && dev[0].orders.size()==1,"resume and history");
        player.setPos(prior);
        System.out.println("NEXUS_GAME_PASS live terminal, amount, stale action, pause, resume, history");
        h.runAfterDelay(23,()->{
            var grid=Grid.scan(dev[2]);
            h.assertTrue(grid.online(dev[2]) && grid.used==7,"network power/channels "+grid.used);
            h.assertTrue(disk.total()==4 && disk.find(Items.OAK_PLANKS.getDefaultInstance())!=null,"one log to four planks");
            System.out.println("NEXUS_GAME_PASS first craft, 7 active channels, power, 4 planks");
            dev[4].recipes.add("minecraft:stick");
            disk.take(disk.entries.getFirst(),4);
            disk.put(Storage.encode(Items.OAK_LOG.getDefaultInstance(),level));
            Manufacturing.order(grid,"minecraft:stick",1);
            h.assertTrue(dev[6].recipes.equals(java.util.List.of("minecraft:oak_planks","minecraft:stick")),"chain");
            h.assertTrue(disk.total()==1,"plan cannot consume");
        });
        h.runAfterDelay(67,()->{
            h.assertTrue(disk.total()==6 && disk.find(Items.STICK.getDefaultInstance()).count==4 &&
                disk.find(Items.OAK_PLANKS.getDefaultInstance()).count==2,"chained result");
            System.out.println("NEXUS_GAME_PASS encoded pattern, dependency planning and output");
            var oven=pos.above().east();
            level.setBlockAndUpdate(oven,net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState());
            ((net.minecraft.world.Container)level.getBlockEntity(oven)).setItem(1,Items.COAL.getDefaultInstance());
            disk.put(Storage.encode(Items.RAW_IRON.getDefaultInstance(),level));
            String smelt="minecraft:iron_ingot_from_smelting_raw_iron";
            dev[4].recipes.add(smelt);
            Manufacturing.order(Grid.scan(dev[2]),smelt,1);
            h.assertTrue(dev[6].recipes.contains(smelt),"smelt plan");
        });
        h.runAfterDelay(320,()->{
            h.assertTrue(dev[6].recipes.isEmpty() && dev[6].furnace==null &&
                disk.find(Items.IRON_INGOT.getDefaultInstance())!=null && disk.total()==7,"furnace");
            System.out.println("NEXUS_GAME_PASS furnace dispatch and collection");
            h.succeed();
        });
    }
}
