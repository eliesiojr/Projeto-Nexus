package dev.nexusstorage;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.item.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;

final class TerminalSmoke {
    static boolean started;
    static int ready,ticks,gab09Fov;
    static Device[] dev;
    static Storage.Disk disk;
    static volatile String failure;
    static TerminalScreen ui;
    static void click(int x,int y,int key){
        ui.mouseClicked(ui.getGuiLeft()+x,ui.getGuiTop()+y,key);
        ui.mouseReleased(ui.getGuiLeft()+x,ui.getGuiTop()+y,key);
    }
    static void side(int index,int b){
        boolean left=ui.getGuiLeft()>=23;
        int offset=ui.getMenu().val(TerminalMenu.HEIGHT)==2?20:0;
        click(left?-12:319-19*(6-index),offset+(left?32+20*index:11),b);
    }
    static void drag(int button,int... xy){
        int x=ui.getGuiLeft(),y=ui.getGuiTop();
        ui.mouseClicked(x+xy[0],y+xy[1],button);
        for(int i=2;i<xy.length;i+=2)ui.mouseDragged(x+xy[i],y+xy[i+1],button,xy[i]-xy[i-2],xy[i+1]-xy[i-1]);
        ui.mouseReleased(x+xy[xy.length-2],y+xy[xy.length-1],button);
    }
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){
        var id=mc.player.getUUID();
        var srv=mc.getSingleplayerServer();
        srv.execute(()->{try{action.accept(srv.getPlayerList().getPlayer(id));}
            catch(Throwable t){failure=t.toString();t.printStackTrace();}});
    }
    static void fieldTest(ServerPlayer player){
        var l=player.serverLevel();
        var origin=player.blockPosition().atY(225);
        var front=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        var facing=Direction.SOUTH;
        var ctrl=origin.west();
        for(var k:new String[]{"controller","drive","formation_plane"}){
            var p=k.equals("controller")?ctrl:k.equals("drive")?ctrl.west():origin;
            l.setBlockAndUpdate(p,Nexus.DEVICES.get(k).get().defaultBlockState().setValue(front,facing));
            ((Device)l.getBlockEntity(p)).owner=player.getUUID();
        }
        var c=(Device)l.getBlockEntity(ctrl);c.activeUntil=l.getGameTime()+20;
        var drive=(Device)l.getBlockEntity(ctrl.west());
        var disk=Storage.get(l).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var plane=(Device)l.getBlockEntity(origin);plane.sample=Items.DIRT.getDefaultInstance();
        disk.put(Storage.encode(plane.sample,l));
        Automation.run(Grid.scan(c),plane);
        check(l.getBlockState(origin.south()).is(net.minecraft.world.level.block.Blocks.DIRT)&&disk.total()==0,"formation");
        l.setBlockAndUpdate(origin,Nexus.DEVICES.get("annihilation_plane").get().defaultBlockState().setValue(front,facing));
        plane=(Device)l.getBlockEntity(origin);plane.owner=player.getUUID();plane.sample=Items.DIRT.getDefaultInstance();
        Automation.run(Grid.scan(c),plane);
        check(l.isEmptyBlock(origin.south())&&disk.total()==1,"annihilation");
        System.out.println("PLANES_PASS 1 -> 0 -> 1");
        var start=origin.east(5);
        for(int i=0;i<3;i++){
            var at=start.east(i);l.setBlockAndUpdate(at,Nexus.DEVICES.get(i==1?"pg_mixer":"cooling_plant").get().defaultBlockState());
            var plant=(Device)l.getBlockEntity(at);plant.owner=player.getUUID();
            var fluid=i==0?ThermalFluids.PURE:i==1?ThermalFluids.PG:ThermalFluids.MIX;
            plant.thermal.out().setFluid(new net.neoforged.neoforge.fluids.FluidStack(fluid.source.get(),1000));
            var filled=net.neoforged.neoforge.fluids.FluidUtil.tryFillContainer(Items.BUCKET.getDefaultInstance(),plant.thermal,1000,player,true);
            check(filled.isSuccess()&&filled.getResult().is(fluid.bucket.get())&&plant.thermal.out().isEmpty(),"bucket "+i);
            plant.thermal.out().setFluid(new net.neoforged.neoforge.fluids.FluidStack(fluid.source.get(),250));
            var tank=net.neoforged.neoforge.fluids.FluidUtil.tryFillContainer(Reservoir.ssd(false).getDefaultInstance(),plant.thermal,250,player,true);
            check(tank.isSuccess()&&Reservoir.fluid(tank.getResult()).getFluidInTank(0).getAmount()==250,"tank "+i);
        }
        System.out.println("BUCKET_PASS 3 fluids and fractional transfer");
        var center=origin.above(6);
        for(int x=-6;x<=6;x++)for(int z=-5;z<=10;z++)l.setBlockAndUpdate(center.offset(x,-1,z),net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
        var towerPos=center.south();
        for(int y=0;y<4;y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(x!=0||z!=0){
            var p=center.offset(x,y,z);
            l.setBlockAndUpdate(p,Nexus.DEVICES.get(p.equals(towerPos)?"mixing_tower":"tower_casing").get().defaultBlockState().setValue(front,facing));
            ((Device)l.getBlockEntity(p)).owner=player.getUUID();
        }
        var tower=(Device)l.getBlockEntity(towerPos);tower.thermal.tick();
        check(tower.thermal.height()==4,"assembled tower");
        player.getAbilities().flying=true;player.onUpdateAbilities();
        player.connection.teleport(center.getX()+4.9,center.getY()+4,center.getZ()+7.2,147,24);
    }
    static void providerScene(ServerPlayer player){
        var l=player.serverLevel();var base=player.blockPosition().atY(216);
        l.setDayTime(5900);
        for(int x=-11;x<=11;x++)for(int z=-6;z<=10;z++){
            var p=base.offset(x,-1,z);
            l.setBlockAndUpdate(p,net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
            if(z==-4)for(int y=1;y<=6;y++)l.setBlockAndUpdate(p.above(y),(y==4?net.minecraft.world.level.block.Blocks.SEA_LANTERN:net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES).defaultBlockState());
        }
        for(int x:new int[]{-2,1}){
            var p=base.east(x);
            l.setBlockAndUpdate(p,Nexus.DEVICES.get("fabricator").get().defaultBlockState());
            var state=Nexus.DEVICES.get(x<0?"provider":"provider_face").get().defaultBlockState();
            state=x<0?state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH):
                state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,Direction.SOUTH);
            l.setBlockAndUpdate(p.south(),state);

        }
        player.connection.teleport(base.getX()+1.4,base.getY(),base.getZ()+5.2,170,15);
    }
    static void cabinetScene(ServerPlayer player){
        var l=player.serverLevel();
        var base=player.blockPosition().atY(216);
        l.setDayTime(5900);
        for(int x=-11;x<=11;x++)for(int z=-5;z<=10;z++){
            var at=base.offset(x,-1,z);
            var tile=(x%4==0||z%5==0)?net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE:net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
            l.setBlockAndUpdate(at,tile.defaultBlockState());
            if(z==-4 || x==-9 || x==9)for(int dy=1;dy<7;dy++)
                l.setBlockAndUpdate(at.above(dy),(dy==5?net.minecraft.world.level.block.Blocks.SEA_LANTERN:net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES).defaultBlockState());
        }
        dev=new Device[3];
        String[] layouts={"SDDDDD","RCDCDD","RCCCCC"};
        boolean referenceReview="1".equals(System.getenv("NEXUS_GAB10_TEST"));
        if(referenceReview)layouts=new String[]{"SDDDDD","RDDDDD","RDDDDD"};
        if("1".equals(System.getenv("NEXUS_THERMAL_TEST"))){
            for(int x=-4;x<=3;x++)for(int y=0;y<4;y++){
                String type=x==-4 && y==0?"demineralizer":x==-2&&y<3?"radiator":
                    x==-1&&y==0?"pump":x==-1&&y==1?"cooling_plant":
                    (x==-1&&y==2||y==3&&x>=-1&&x<=0)?"coolant_pipe":
                    x>=0&&y<3?(y==2 && x%2==0?"server_rack":y==2?"compute_shelf":"storage_shelf"):null;
                if(type==null)continue;
                var at=base.offset(x,y,0);
                var state=Nexus.DEVICES.get(type).get().defaultBlockState();
                if(type.equals("coolant_pipe")){
                    for(var side:Direction.values()){
                        var near=l.getBlockState(at.relative(side)).getBlock();
                        if(near instanceof DeviceBlock part&&(part.kind.equals("cooling_plant")||part.kind.equals("coolant_pipe")||part.kind.equals("server_rack")))
                            state=state.setValue(Cable.ENDS.get(side),true);
                    }
                }else state=state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
                l.setBlockAndUpdate(at,state);
                var part=(Device)l.getBlockEntity(at);part.owner=player.getUUID();
                if(type.equals("cooling_plant"))part.thermal.fill(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.MIX.source.get(),3000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                if(type.equals("server_rack")){
                    part.power.receiveEnergy(2000000,false);
                    dev[x/2]=part;
                }
            }
            for(int j=0;j<2;j++){
                installRackHardware(dev[j],5);
                for(var shelf:ServerRack.shelves(dev[j]))if(shelf.drive())for(int k=0;k<6;k++)
                    Storage.get(l).insert(shelf,k,Nexus.DISKS.getFirst().get().getDefaultInstance());
            }
            player.connection.teleport(base.getX()-1.6,base.getY()+.05,base.getZ()+6.5,-164,-3);
            return;
        }
        for(int j=0;j<3;j++)for(int i=0;i<6;i++){
            var at=base.offset(-3+2*j+i%2,2-i/2,0);
            String key=switch(layouts[j].charAt(i)){
                case 'S'->"drive";case 'R'->"server_rack";
                case 'D'->"drive";default->"compute_shelf";};
            if(j==2&&i==2)key="storage_shelf";
            if(j==2&&i==3)key="drive";
            l.setBlockAndUpdate(at,Nexus.DEVICES.get(key).get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
            var d=(Device)l.getBlockEntity(at);d.owner=player.getUUID();
            if(i==0)dev[j]=d;
            if(referenceReview&&j>0&&(i==0||i==2||i==4)){
                d.module=Guide.item(i==0?"cpu_2":i==2?(j==1?"ram_2":"gpu_2"):(j==1?"gpu_2":"ram_2")).getDefaultInstance();
                d.setChanged();
            }else if(!referenceReview&&j==1&&(i==1||i==3||i==4)){
                d.module=Guide.item(i==1?"cpu_2":i==3?"ram_2":"gpu_2").getDefaultInstance();
                d.setChanged();
            }else if(!referenceReview&&j==2&&i>0&&i<5){
                d.module=Guide.item(switch(i){case 1->"cpu_2";case 2->"ram_2";case 3->"gpu_2";default->"cpu_3";}).getDefaultInstance();
                d.setChanged();
            }else if(key.equals("drive")||j==1&&i==0||j==2&&i==5){
                int mask=j==0?(i==4?0:i==5?0x33:255):(i==5?15:255);
                for(int k=0;k<8;k++)if((mask&(1<<k))!=0)
                    Storage.get(l).insert(d,k,Nexus.DISKS.getFirst().get().getDefaultInstance());
            }
            if(key.equals("server_rack")){
                installRearHardware(d,2);
                if(referenceReview)d.rear[2]=Guide.item("psu_2").getDefaultInstance();
                else if(j==2)d.module=Guide.item("cpu_2").getDefaultInstance();
                ServerRack.sync(d);
            }
        }
        for(var root:dev)Cabinet.refresh(l,root.getBlockPos());
        if(referenceReview){
            for(int j=1;j<3;j++)check(Cabinet.formed(dev[j])&&ServerRack.supply(dev[j])>0,"reference rack formed with rear hardware");
            player.getAbilities().flying=true;player.onUpdateAbilities();
            player.connection.teleport(base.getX(),base.getY()+.05,base.getZ()+5.65,180,0);
        }else player.connection.teleport(base.getX()-1.55,base.getY(),base.getZ()+5.35,-160,1);
    }
    // Actual game scene for the final cabinet design review, with visible physical port states.
    static void finalCabinetScene(ServerPlayer player){
        var level=player.serverLevel();
        var base=player.blockPosition().atY(216);
        level.setDayTime(5900);
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){
            var at=base.offset(x,-1,z);
            level.setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
            for(int y=0;y<5;y++)level.removeBlock(at.above(y+1),false);
        }
        dev=new Device[2];
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        for(int j=0;j<2;j++){
            int height=j==0?3:2;
            var rootPos=base.offset(j==0?-3:1,height-1,0);
            for(int i=0;i<2*height;i++){
                var pos=rootPos.below(i/2).east(i%2);
                String key=i==0?"server_rack":i%3==0?"compute_shelf":i%3==1?"drive":"storage_shelf";
                level.setBlockAndUpdate(pos,Nexus.DEVICES.get(key).get().defaultBlockState().setValue(facing,Direction.SOUTH));
                var part=(Device)level.getBlockEntity(pos);part.owner=player.getUUID();
                if(i==0){dev[j]=part;installRearHardware(part,3);part.rear[2]=Guide.item("psu_3").getDefaultInstance();}
                String hardware=j==0?(i==1?"cpu_3":i==2?"ram_3":i==3?"gpu_2":null):(i==0?"cpu_2":i==1?"ram_2":null);
                if(hardware!=null){part.module=Guide.item(hardware).getDefaultInstance();part.setChanged();}
                else for(int slot=0;slot<(i==5?4:8);slot++)Storage.get(level).insert(part,slot,Nexus.DISKS.getFirst().get().getDefaultInstance());
            }
            ServerRack.sync(dev[j]);Cabinet.refresh(level,rootPos);
            check(Cabinet.formed(dev[j])&&dev[j].getBlockState().getValue(Cabinet.NET_PORT)==1,"formed DATA port");
        }
        // Connect the two heights with a paired elbow, keeping all three-dimensional fittings visible.
        var pipes=new java.util.ArrayList<BlockPos>();
        for(int x=-3;x<=0;x++)pipes.add(base.offset(x,1,-1));
        for(int x=0;x<=2;x++)pipes.add(base.offset(x,0,-1));
        for(var pos:pipes){
            level.setBlockAndUpdate(pos,Nexus.DEVICES.get(Pg25Tower.PIPE).get().defaultBlockState());
            ((Device)level.getBlockEntity(pos)).owner=player.getUUID();
        }
        for(var pos:pipes){
            var state=level.getBlockState(pos);var block=(CoolantPipe)state.getBlock();
            for(var dir:Direction.values())state=block.updateShape(state,dir,level.getBlockState(pos.relative(dir)),level,pos,pos.relative(dir));
            level.setBlockAndUpdate(pos,state);
        }
        // Leave several sockets empty so the final review can inspect their cavities.
        previewCable(player,dev[0].getBlockPos().north(),"cable_cat6",false);
        previewCable(player,dev[1].getBlockPos().east().above(),"cable_cat6",false);
        previewCable(player,base.west(3).north(),"cable_fiber",false);
        previewCable(player,base.west(2).north(),"cable_cat6",true);
        for(int x=1;x<=2;x++)level.removeBlock(base.offset(x,-1,0),false);
        previewCable(player,base.offset(1,-1,0),"cable_fiber",false);
        previewCable(player,base.offset(2,-1,0),"cable_cat6",true);
        // Open a service trench immediately behind the compact cabinet for the underside view.
        for(int x=0;x<=3;x++)for(int z=-3;z<=-1;z++)level.removeBlock(base.offset(x,-1,z),false);
        player.getAbilities().flying=true;player.onUpdateAbilities();
        finalCabinetView(player,0);
    }
    private static void previewCable(ServerPlayer player,BlockPos pos,String id,boolean power){
        var l=player.serverLevel();
        l.setBlockAndUpdate(pos,Nexus.DEVICES.get(id).get().defaultBlockState());
        var cable=(Device)l.getBlockEntity(pos);cable.owner=player.getUUID();
        if(power)cable.module=Guide.item("energy_card_1").getDefaultInstance();
        cable.setChanged();
        var state=l.getBlockState(pos);var block=(Cable)state.getBlock();
        for(var dir:Direction.values())state=block.updateShape(state,dir,l.getBlockState(pos.relative(dir)),l,pos,pos.relative(dir));
        l.setBlockAndUpdate(pos,state);
    }
    private static void finalCabinetView(ServerPlayer player,int view){
        var a=dev[0].getBlockPos();
        var b=dev[1].getBlockPos();
        double x=(a.getX()+b.getX()+1)/2.0,y=a.getY()-2,z=a.getZ()+.5;
        switch(view){
            case 0->player.connection.teleport(x+1.9,y+1.6,z+6.4,164,15);
            case 1->player.connection.teleport(x-1.7,y+2.0,z-6.7,-15,17);
            case 2->player.connection.teleport(x+1.0,y+5.7,z-5.0,10,48);
            default->player.connection.teleport(b.getX()+1.0,y-2.75,z-2.7,0,-25);
        }
    }
    private static void installRearHardware(Device rack,int tier){
        rack.rear[0]=Guide.item("nic_"+tier).getDefaultInstance();
        rack.rear[1]=Guide.item("psu_"+tier).getDefaultInstance();
    }
    private static void installRackHardware(Device rack,int tier){
        installRearHardware(rack,tier);
        rack.module=Guide.item("cpu_"+tier).getDefaultInstance();
        var shelves=ServerRack.shelves(rack);
        for(int i=0;i<Math.min(2,shelves.size());i++){
            var part=shelves.get(i);
            part.module=Guide.item((i==0?"ram_":"gpu_")+tier).getDefaultInstance();
            part.setChanged();
        }
        ServerRack.sync(rack);
        Cabinet.refresh(rack.server(),rack.getBlockPos());
    }
    static void rackScene(ServerPlayer player){
        var l=player.serverLevel();var base=player.blockPosition().atY(214);
        for(int x=-9;x<=9;x++)for(int z=-7;z<=6;z++){
            var p=base.offset(x,-2,z);
            l.setBlockAndUpdate(p,(z==6 || x%5==0 ?net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE:net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE).defaultBlockState());
            if(z==5)for(int y=1;y<=7;y++)l.setBlockAndUpdate(p.above(y),(y==5?net.minecraft.world.level.block.Blocks.SEA_LANTERN:net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES).defaultBlockState());
        }
        dev=new Device[2];
        for(int i=0;i<2;i++){
            var p=base.east(3*i);
            l.setBlockAndUpdate(p.below(),Nexus.DEVICES.get("heat_sink").get().defaultBlockState());
            ((Device)l.getBlockEntity(p.below())).owner=player.getUUID();
            l.setBlockAndUpdate(p,Nexus.DEVICES.get("server_rack").get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH)
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN,i==0));
            var d=dev[i]=(Device)l.getBlockEntity(p);d.owner=player.getUUID();
            installRackHardware(d,2);d.power.receiveEnergy(1000000,false);
        }
        for(int x=-3;x<=-1;x++){
            var p=base.east(x);
            l.setBlockAndUpdate(p,Nexus.DEVICES.get(x==-3?"drive":x==-2?"data_switch":"cable_cat6").get().defaultBlockState());
            ((Device)l.getBlockEntity(p)).owner=player.getUUID();
            if(x==-2)l.setBlockAndUpdate(p,l.getBlockState(p).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
        }
        var line=base.west();
        l.setBlockAndUpdate(line,l.getBlockState(line).setValue(Cable.ENDS.get(Direction.EAST),true).setValue(Cable.ENDS.get(Direction.WEST),true));
        for(int i=2;i<=3;i++)l.setBlockAndUpdate(base.west(i).below(),net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        if(!Grid.scan(dev[0]).nodes.contains(l.getBlockEntity(base.west(3))))throw new AssertionError("preview wiring");
        player.connection.teleport(base.getX()-0.35,base.getY()-1,base.getZ()-3.7,-5,5);
    }
    static void coolingScene(ServerPlayer player){
        var base=dev[0].getBlockPos();
        var l=player.serverLevel();
        for(int i=0;i<4;i++){
            var show=base.offset(i-1,0,4);
            String type=new String[]{"chiller","pump","radiator","link_hub"}[i];
            l.setBlockAndUpdate(show.below(),net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            l.setBlockAndUpdate(show,Nexus.DEVICES.get(type).get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
        }
        player.connection.teleport(base.getX()+1.18,base.getY()-1,base.getZ()+1.46,4,3);
    }
    static void setup(ServerPlayer p){
        var level=p.serverLevel();var pos=p.blockPosition().east(3).above();
        String[] types={"controller","drive","terminal_face","patterns","provider","fabricator","mini_rack","generator"};
        BlockPos[] coords={pos,pos.east(2),pos.north(),pos.south(),pos.above(),pos.above(2),pos.west(),pos.below()};
        dev=new Device[types.length];
        for(int i=0;i<types.length;i++){
            level.setBlockAndUpdate(coords[i],Nexus.DEVICES.get(types[i]).get().defaultBlockState());
            dev[i]=(Device)level.getBlockEntity(coords[i]);dev[i].owner=p.getUUID();
        }
        level.setBlockAndUpdate(pos.east(),Nexus.DEVICES.get("cable_cat5").get().defaultBlockState());
        ((Device)level.getBlockEntity(pos.east())).owner=p.getUUID();
        var extra=pos.east().above();
        level.setBlockAndUpdate(extra,Nexus.DEVICES.get("provider").get().defaultBlockState());
        ((Device)level.getBlockEntity(extra)).owner=p.getUUID();
        level.setBlockAndUpdate(extra.above(),net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState());
        dev[1].bays[1]=Reservoir.ssd(false).getDefaultInstance();
        Reservoir.exchange(new Reservoir.Port(dev[1],1,false,dev[1].bays[1]),Items.WATER_BUCKET.getDefaultInstance(),false);
        dev[1].bays[2]=Reservoir.ssd(true).getDefaultInstance();
        if(Reservoir.mek())ChemSmoke.demo(dev[1].bays[2]);
        dev[1].bays[3]=Reservoir.ssd(false).getDefaultInstance();
        Reservoir.exchange(new Reservoir.Port(dev[1],3,false,dev[1].bays[3]),Items.LAVA_BUCKET.getDefaultInstance(),false);
        dev[7].fuel=80000;dev[0].activeUntil=level.getGameTime()+12;
        dev[6].module=Nexus.ITEMS_REF.get("compute_basic").get().getDefaultInstance();
        disk=Storage.get(level).insert(dev[1],0,Nexus.DISKS.get(0).get().getDefaultInstance());
        disk.put(Storage.encode(new ItemStack(Items.OAK_LOG,12),level));
        disk.put(Storage.encode(new ItemStack(Nexus.ITEMS_REF.get("blank_pattern").get(),6),level));
        dev[4].recipes.add("minecraft:oak_planks");
        p.getInventory().setItem(9,new ItemStack(Items.STICK));
        p.getInventory().setItem(10,new ItemStack(Items.STONE));
        p.getInventory().setItem(11,new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
        p.getInventory().setItem(12,new ItemStack(Items.DIAMOND_SWORD));
        p.getInventory().setItem(13,new ItemStack(Items.NETHERITE_INGOT));
        System.out.println("COMPLEX setup "+dev[2].kind+" "+Grid.scan(dev[2]).reason(dev[2]));
        dev[2].use(p,ItemStack.EMPTY,Direction.UP);
        check(p.containerMenu instanceof TerminalMenu,"initial server menu "+p.containerMenu);
    }
    static final String plugin=System.getenv("NEXUS_DIRECT");
    static void transfer(Minecraft mc,String id){
        var key=net.minecraft.resources.ResourceLocation.parse(id);
        if("jei".equals(plugin))ViewerSmoke.directJei(mc,ui,key);else ViewerSmoke.directEmi(ui,key);
    }
    private static void thermalFixture(ServerPlayer p,int type){
        var l=p.serverLevel();
        var pos=p.blockPosition().east(3).above();
        String id=type==1?"demineralizer":type==2?"pg_mixer":"mixing_tower";
        l.setBlockAndUpdate(pos,Nexus.DEVICES.get(id).get().defaultBlockState());
        var d=(Device)l.getBlockEntity(pos);
        d.owner=p.getUUID();
        var t=d.thermal;
        var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
        if(type==3){
            var center=pos.relative(d.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite());
            for(int y=0;y<2;y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
                var at=center.offset(x,y,z);
                if(at.equals(pos))continue;
                if(x==0&&z==0){l.removeBlock(at,false);continue;}
                l.setBlockAndUpdate(at,Nexus.DEVICES.get("tower_casing").get().defaultBlockState());
                ((Device)l.getBlockEntity(at)).owner=p.getUUID();
            }
            check(t.height()==2,"formed tower");
            t.fill(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PG.source.get(),4000),execute);
        }
        if(type==2){
            t.items.setStackInSlot(0,new ItemStack(Items.SUGAR,64));
            t.items.setStackInSlot(1,new ItemStack(Items.SLIME_BALL,16));
            t.items.setStackInSlot(2,new ItemStack(Items.REDSTONE,16));
        }
        t.fill(new net.neoforged.neoforge.fluids.FluidStack(type==1?net.minecraft.world.level.material.Fluids.WATER:ThermalFluids.PURE.source.get(),12000),execute);
        d.power.receiveEnergy(90000,false);
        t.tick();
        d.use(p,ItemStack.EMPTY,Direction.UP);
        var menu=(ThermalMenu)p.containerMenu;
        check(!menu.clickMenuButton(p,6),"invalid button");
        d.owner=java.util.UUID.randomUUID();
        check(!menu.clickMenuButton(p,0)&&t.enabled,"foreign player");
        d.owner=p.getUUID();
        var origin=p.position();
        p.setPos(origin.x+20,origin.y,origin.z);
        check(!menu.clickMenuButton(p,0)&&t.enabled,"too far");
        p.setPos(origin.x,origin.y,origin.z);
    }

    private static void towerView(net.minecraft.server.level.ServerPlayer p,Device d,int view){
        var s=Pg25Tower.layout(d.kind);var b=d.getBlockPos();
        double cx=b.getX()-s.mid()+s.w()/2.0,cy=b.getY()-1+s.h()/2.0,cz=b.getZ()+s.depth()/2.0;
        double dist=Math.max(s.w(),Math.max(s.h(),s.depth()))*1.7+1;
        if(view==2){
            p.connection.teleport(cx,b.getY()-1+s.h()+dist-1.62,cz,180,90);return;
        }
        double dx=dist*.55*(view==0?-1:1),dz=dist*(view==0?-1:1),dy=dist*.65;
        float yaw=(float)Math.toDegrees(Math.atan2(dx,-dz));
        float pitch=(float)Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz)));
        p.connection.teleport(cx+dx,cy+dy-1.62,cz+dz,yaw,pitch);
    }
    static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        if(++ticks>2200)throw new AssertionError("timeout "+mc.screen);
        if(!mc.isGameLoadFinished() || mc.getOverlay()!=null)return;
        if(!started){
            started=true;
            String name="NexusTerminalTest-"+System.currentTimeMillis();
            var settings=new LevelSettings(name,GameType.CREATIVE,false,net.minecraft.world.Difficulty.PEACEFUL,true,
                new GameRules(),WorldDataConfiguration.DEFAULT);
            mc.options.pauseOnLostFocus=false;
            mc.options.renderDistance().set(3);
            mc.createWorldOpenFlows().createFreshLevel(name,settings,new WorldOptions(13L,false,false),
                WorldPresets::createNormalWorldDimensions,mc.screen);
            return;
        }
        mc.getToasts().clear();
        if(mc.player==null || mc.level==null || ++ready<80)return;
        if("1".equals(System.getenv("NEXUS_PG25_TOWER_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;mc.options.fov().set(40);}
            if(ready>=80&&ready<440){
                int i=(ready-80)/120,step=(ready-80)%120;
                if(step==0)server(mc,p->{
                    var l=p.serverLevel();var s=Pg25Tower.LAYOUTS[i];
                    var base=p.blockPosition().atY(220+i*15);var origin=base.above();
                    var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
                    l.setDayTime(1000);
                    for(int x=-7;x<=7;x++)for(int z=-5;z<=s.depth()+5;z++)
                        l.setBlockAndUpdate(base.offset(x,-1,z),net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
                    l.setBlockAndUpdate(origin,Nexus.DEVICES.get(s.id()).get().defaultBlockState().setValue(facing,Direction.NORTH));
                    var d=(Device)l.getBlockEntity(origin);d.owner=p.getUUID();
                    for(int y=0;y<s.h();y++)for(int z=0;z<s.depth();z++)for(int x=0;x<s.w();x++){
                        var id=s.expected(x,z,y);if(id==null||id.equals(s.id()))continue;
                        var pos=Pg25Tower.at(d,s,x,z,y);
                        l.setBlockAndUpdate(pos,Nexus.DEVICES.get(id).get().defaultBlockState().setValue(facing,Direction.NORTH));
                        ((Device)l.getBlockEntity(pos)).owner=p.getUUID();
                    }
                    d.thermal.tick();check(Pg25Tower.formed(d),"V tower world "+s.id());dev=new Device[]{d};
                    p.getAbilities().flying=true;p.onUpdateAbilities();
                    towerView(p,d,0);
                });
                if(step==30)ModelSmoke.capture(mc,"pg25-v-"+i+"-front");
                if(step==35)server(mc,p->towerView(p,dev[0],1));
                if(step==65)ModelSmoke.capture(mc,"pg25-v-"+i+"-rear");
                if(step==70)server(mc,p->towerView(p,dev[0],2));
                if(step==105)ModelSmoke.capture(mc,"pg25-v-"+i+"-top");
            }
            if(ready==440)server(mc,p->{
                var d=dev[0];var l=p.serverLevel();var s=Pg25Tower.layout(d.kind);
                var pipe=Pg25Tower.at(d,s,s.mid(),s.depth()-1,0).south();
                var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
                for(int x=3;x<=12;x++)for(int z=-1;z<=5;z++){
                    l.setBlockAndUpdate(pipe.offset(x,-1,z),net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
                    l.removeBlock(pipe.offset(x,0,z),false);
                }
                for(int offset:new int[]{4,8}){
                    var rackPos=pipe.east(offset).north().above();
                    l.setBlockAndUpdate(rackPos,Nexus.DEVICES.get("server_rack").get().defaultBlockState().setValue(facing,Direction.NORTH));
                    var rack=(Device)l.getBlockEntity(rackPos);rack.owner=d.owner;
                    for(int i=1;i<=3;i++){
                        var pos=rackPos.below(i/2).west(i%2);
                        l.setBlockAndUpdate(pos,Nexus.DEVICES.get("drive").get().defaultBlockState().setValue(facing,Direction.NORTH));
                        ((Device)l.getBlockEntity(pos)).owner=d.owner;
                    }
                    Cabinet.refresh(l,rackPos);
                    installRackHardware(rack,6);
                    if(offset==4){
                        rack.rear[2]=Guide.item("psu_3").getDefaultInstance();
                        ServerRack.sync(rack);
                    }
                    check(rack.getBlockState().getValue(ServerRack.REAR_MASK)==(offset==4?7:3),"rear hardware occupancy");
                    rack.power.receiveEnergy(3000000,false);
                }
                for(int i=0;i<=8;i++){
                    var pos=pipe.east(i);
                    l.setBlockAndUpdate(pos,Nexus.DEVICES.get(Pg25Tower.PIPE).get().defaultBlockState());
                    ((Device)l.getBlockEntity(pos)).owner=d.owner;
                }
                for(int i=0;i<=8;i++){
                    var pos=pipe.east(i);var state=l.getBlockState(pos);var block=(CoolantPipe)state.getBlock();
                    for(var dir:Direction.values())state=block.updateShape(state,dir,l.getBlockState(pos.relative(dir)),l,pos,pos.relative(dir));
                    l.setBlockAndUpdate(pos,state);
                    check(state.getValue(Cable.ENDS.get(Direction.NORTH))==(i==0||i==3||i==4||i==7||i==8),"V duct rear sockets");
                    check(state.getValue(Cable.ENDS.get(Direction.WEST))==(i>0)&&state.getValue(Cable.ENDS.get(Direction.EAST))==(i<8),"V duct continuity");
                }
                d.power.receiveEnergy(d.power.getMaxEnergyStored(),false);
                d.thermal.tanks[0].setFluid(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.MIX.source.get(),16000));
                d.thermal.tick();d.thermal.tick();d.thermal.tick();
                check(d.thermal.circulated>0,"V client flow");
                for(int offset:new int[]{4,8})
                    check(ThermalGrid.read((Device)l.getBlockEntity(pipe.east(offset).north().above()),false).supply()>0,"V paired rack flow");
                p.connection.teleport(pipe.getX()+4.5,pipe.getY()+3.8,pipe.getZ()+11,180,23);
            });
            if(ready==475)ModelSmoke.capture(mc,"pg25-v-connections");
            if(ready==480)server(mc,p->{
                var d=dev[0];var s=Pg25Tower.layout(d.kind);
                var pipe=Pg25Tower.at(d,s,s.mid(),s.depth()-1,0).south();
                p.connection.teleport(pipe.getX()+5.5,pipe.getY()+1.4,pipe.getZ()+5,166,21);
            });
            if(ready==510)ModelSmoke.capture(mc,"pg25-v-connection-detail");
            if(ready==515){mc.options.hideGui=false;mc.options.fov().set(70);}
            if(ready==515)server(mc,p->{
                var d=dev[0];var b=d.getBlockPos();
                p.connection.teleport(b.getX()+.5,b.getY()-1,b.getZ()-2.5,0,0);
                d.use(p,ItemStack.EMPTY,Direction.NORTH);
            });
            if(ready==550){
                var screen=(ThermalScreen)mc.screen;
                check(screen.getMenu().get(0)==5&&screen.getMenu().amount(14)>0&&screen.getMenu().get(16)>0,"V tower panel");
                ModelSmoke.capture(mc,"pg25-v-panel");
                screen.mouseClicked(screen.getGuiLeft()+285,screen.getGuiTop()+10,0);
            }
            if(ready==565){
                check(((ThermalScreen)mc.screen).getMenu().get(1)==0,"V tower pause");
                mc.player.closeContainer();System.out.println("PG25_V_CLIENT_PASS");
                mc.level.disconnect();mc.stop();
            }
            return;
        }

        if("1".equals(System.getenv("NEXUS_PG25_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80)server(mc,p->{
                var l=p.serverLevel();
                var base=p.blockPosition().atY(220);
                l.setDayTime(1000);
                var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
                for(int x=-6;x<=6;x++)for(int z=-7;z<=7;z++)
                    l.setBlockAndUpdate(base.offset(x,-1,z),net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState());
                var pos=base.above();
                l.setBlockAndUpdate(pos,Nexus.DEVICES.get(Pg25Mixer.ID).get().defaultBlockState().setValue(facing,Direction.NORTH));
                var d=(Device)l.getBlockEntity(pos);d.owner=p.getUUID();
                for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
                    if(x==0&&z==0&&y==0)continue;
                    var at=Pg25Mixer.at(d,x,z,y);
                    l.setBlockAndUpdate(at,Nexus.DEVICES.get(Pg25Mixer.expected(x,z,y)).get().defaultBlockState().setValue(facing,Direction.NORTH));
                    ((Device)l.getBlockEntity(at)).owner=p.getUUID();
                }
                d.thermal.tick();check(Pg25Mixer.formed(d),"PG25 world assembly");
                dev=new Device[]{d};
                p.getAbilities().flying=true;p.onUpdateAbilities();
                p.connection.teleport(base.getX()+2.2,base.getY()+1.1,base.getZ()-4.8,22,13);
            });
            if(ready==125)ModelSmoke.capture(mc,"pg25-mixer-front");
            if(ready==130)server(mc,p->{
                var b=dev[0].getBlockPos();
                p.connection.teleport(b.getX()-1.9,b.getY()+.1,b.getZ()+5.8,-154,13);
            });
            if(ready==170)ModelSmoke.capture(mc,"pg25-mixer-rear");
            if(ready==175)server(mc,p->{
                var d=dev[0];var b=d.getBlockPos();
                p.connection.teleport(b.getX()+.5,b.getY()-1,b.getZ()-2.5,0,0);
                d.thermal.tanks[0].setFluid(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PURE.source.get(),12000));
                d.thermal.tanks[1].setFluid(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.PG.source.get(),4000));
                d.thermal.out().setFluid(new net.neoforged.neoforge.fluids.FluidStack(ThermalFluids.MIX.source.get(),3000));
                d.power.receiveEnergy(120000,false);d.thermal.configure(2);d.use(p,ItemStack.EMPTY,Direction.NORTH);
            });
            if(ready==210){
                var screen=(ThermalScreen)mc.screen;
                check(screen.getMenu().get(0)==4&&screen.getMenu().get(9)>3000,"PG25 production panel");
                ModelSmoke.capture(mc,"pg25-mixer-panel");
                screen.mouseClicked(screen.getGuiLeft()+285,screen.getGuiTop()+10,0);
            }
            if(ready==225){
                check(((ThermalScreen)mc.screen).getMenu().get(1)==0,"PG25 pause");
                mc.player.closeContainer();System.out.println("PG25_CLIENT_PASS");
                mc.level.disconnect();mc.stop();
            }
            return;
        }
        if("1".equals(System.getenv("NEXUS_BOOK_TEST"))){
            String[] pages={"mixing_tower","server_rack","provider_face","controller","pg_mixer","importer","fabricator","ram_2","ssd_256m",Pg25Mixer.ID,Pg25Tower.SMALL,Pg25Tower.MEDIUM,Pg25Tower.LARGE,"compute_shelf"};
            int idx=(ready-80)/55, step=(ready-80)%55;
            if(idx>=pages.length){
                if(step==0)GuideScreen.open("mixing_tower");
                var b=(GuideScreen)mc.screen;
                if(step==5)b.mouseClicked(b.sx(333),b.sy(198),0);
                if(step==9){check(b.preview(),"preview via sidebar");b.mouseClicked(b.sx(245),b.sy(171),0);}
                if(step==14){
                    check(b.rear,"rear view");
                    ModelSmoke.capture(mc,"book-rear");
                    b.mouseClicked(b.sx(330),b.sy(195),0);
                }
                if(step==18){
                    check(!b.preview()&&b.showing(Pg25Mixer.ID),"back to current");
                    b.mouseClicked(b.sx(32),b.sy(15),0);
                    for(char c:"ram_2".toCharArray())b.charTyped(c,0);
                }
                if(step==22)b.keyPressed(257,0,0);
                if(step==26){
                    check(b.showing("ram_2"),"search result");
                    System.out.println("GUIDE_3D_PASS");mc.setScreen(null);mc.level.disconnect();mc.stop();
                }
                return;
            }
            if(step==0)GuideScreen.open(pages[idx]);
            if(step==5)ModelSmoke.capture(mc,"book-page-"+idx);
            if(step==8||step==15||step==23||step==32||step==44){
                var b=(GuideScreen)mc.screen;
                int x=step==8?245:step==44?249:225;
                int y=step==8?42:184;
                check(b.mouseClicked(b.sx(x),b.sy(y),0),"scene click "+idx+" "+step);
            }
            if(step==39)ModelSmoke.capture(mc,"book-scene-"+idx);
            if(step==49){
                check(((GuideScreen)mc.screen).assembled(),"rotate and advance "+idx);
                ModelSmoke.capture(mc,"book-spin-"+idx);
            }
            if(idx==0 && step>=50){
                var b=(GuideScreen)mc.screen;
                if(step==50)b.mouseClicked(b.sx(336),b.sy(43),0);
                if(step==52){check(b.preview(),"preview mixer");ModelSmoke.capture(mc,"book-mixer");b.mouseClicked(b.sx(324),b.sy(36),0);}
                if(step==54)ModelSmoke.capture(mc,"book-cooler");
            }
            return;
        }
        if("1".equals(System.getenv("NEXUS_PANEL_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80)server(mc,p->{
                var pos=p.blockPosition().east(2);
                var level=p.serverLevel();
                level.setBlockAndUpdate(pos,Nexus.DEVICES.get("mixing_tower").get().defaultBlockState());
                var d=(Device)level.getBlockEntity(pos);
                d.owner=p.getUUID();
                d.power.receiveEnergy(90000,false);
                d.use(p,ItemStack.EMPTY,Direction.UP);
            });
            if(ready==120 || ready==135 || ready==150){
                var s=(ThermalScreen)mc.screen;
                var m=s.getMenu();
                check(m.get(0)==3 && m.amount(3)==90000,"tower sync");
                if(ready==120){
                    ModelSmoke.capture(mc,"thermal-production");
                    s.mouseClicked(s.getGuiLeft()+80,s.getGuiTop()+121,0);
                }else if(ready==135){
                    check(m.get(2)==1,"25%");
                    s.mouseClicked(s.getGuiLeft()+285,s.getGuiTop()+10,0);
                }else{
                    check(m.get(1)==0,"pause");
                    s.mouseClicked(s.getGuiLeft()+267,s.getGuiTop()+10,0);
                    s.mouseClicked(s.getGuiLeft()+234,s.getGuiTop()+10,0);
                }
            }
            if(ready==160)ModelSmoke.capture(mc,"thermal-loop");
            if(ready==170){mc.player.closeContainer();System.out.println("PANEL_PASS");}
            if(ready==180)GuideScreen.open("mixing_tower");
            if(ready==190){
                var b=(GuideScreen)mc.screen;
                b.mouseClicked(b.sx(245),b.sy(42),0);
            }
            if(ready==200){
                var b=(GuideScreen)mc.screen;
                b.mouseClicked(b.sx(160),b.sy(202),0);
                check(b.operating(),"guide operation");
            }
            if(ready==210){ModelSmoke.capture(mc,"thermal-guide");System.out.println("OPERATION_PASS");}
            if(ready==215)mc.setScreen(null);
            if(ready>=220 && ready<400){
                int type=1+(ready-220)/60;
                int step=(ready-220)%60;
                if(step==0)server(mc,p->thermalFixture(p,type));
                if(step==22&&type==1){
                    var screen=(ThermalScreen)mc.screen;
                    screen.mouseClicked(screen.getGuiLeft()+267,screen.getGuiTop()+10,0);
                }
                if(step==32){
                    var s=(ThermalScreen)mc.screen;
                    var m=s.getMenu();
                    check(m.get(0)==type && m.get(type==3?9:8)>0 && m.get(16)>0,"active tanks "+type);
                    if(type==2)check(m.get(18)==4*m.get(19) && m.get(19)==m.get(20),"reagents");
                    ModelSmoke.capture(mc,"thermal-active-"+type);
                    s.mouseClicked(s.getGuiLeft()+28+55*(type+1),s.getGuiTop()+121,0);
                }
                if(step==48){
                    check(((ThermalScreen)mc.screen).getMenu().get(2)==type+1,"mode "+type);
                    mc.player.closeContainer();
                    System.out.println("THERMAL_MACHINE_PASS "+type);
                }
            }
            if(ready==405){mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_FIELD_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;server(mc,TerminalSmoke::fieldTest);}
            if(ready==155)ModelSmoke.capture(mc,"torre27");
            if(ready==165){
                mc.options.hideGui=false;
                for(int i=0;i<10;i++)GuideShortcut.track(Guide.item("provider_face").getDefaultInstance());
                check(mc.screen instanceof GuideScreen guide && guide.showing("provider_face"),"direct provider guide");
            }
            if(ready==174)ModelSmoke.capture(mc,"manual27");
            if(ready==177 && mc.screen instanceof GuideScreen screen)screen.mouseClicked(screen.sx(243),screen.sy(42),0);
            if(ready==190)ModelSmoke.capture(mc,"exemplo27");
            if(ready==193 && mc.screen instanceof GuideScreen book)book.mouseClicked(book.sx(30),book.sy(32),0);
            if(ready>=198 && ready<=234 && (ready-198)%6==0){
                int topic=(ready-198)/6;
                check(mc.screen instanceof GuideScreen guide && guide.comparing(topic),"guide table "+topic);
                ModelSmoke.capture(mc,"comparacao28-"+topic);
            }
            if(ready>=200 && ready<=230 && (ready-200)%6==0 && mc.screen instanceof GuideScreen book)
                book.mouseClicked(book.sx(240),book.sy(200),0);
            if(ready==242){System.out.println("BOOK_PASS 7 tables");mc.setScreen(null);mc.options.hideGui=false;System.out.println("FIELD_PASS");mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_PROVIDER_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;server(mc,TerminalSmoke::providerScene);}
            if(ready==140)ModelSmoke.capture(mc,"provedores27");
            if(ready==150)server(mc,p->p.connection.teleport(p.getX()+1.45,p.getY()-.0,p.getZ()-2.05,125,22));
            if(ready==193)ModelSmoke.capture(mc,"encaixe27");
            if(ready==205){mc.options.hideGui=false;System.out.println("PROVIDER_PASS");mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_GAB09_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;gab09Fov=mc.options.fov().get();mc.options.fov().set(45);server(mc,TerminalSmoke::finalCabinetScene);}
            if(ready==145)ModelSmoke.capture(mc,"gab09-frente");
            if(ready==155)server(mc,p->finalCabinetView(p,1));
            if(ready==200)ModelSmoke.capture(mc,"gab09-traseira");
            if(ready==210)server(mc,p->finalCabinetView(p,2));
            if(ready==255)ModelSmoke.capture(mc,"gab09-topo");
            if(ready==265){mc.options.fov().set(70);server(mc,p->finalCabinetView(p,3));}
            if(ready==310)ModelSmoke.capture(mc,"gab09-base");
            if(ready==320){mc.options.fov().set(45);server(mc,p->{Cabinet.toggle(dev[0]);Cabinet.toggle(dev[1]);finalCabinetView(p,0);});}
            if(ready==365)ModelSmoke.capture(mc,"gab09-aberto");
            if(ready==385){mc.options.hideGui=false;mc.options.fov().set(gab09Fov);System.out.println("GAB09_CLIENT_PASS");mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_GAB10_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;gab09Fov=mc.options.fov().get();mc.options.fov().set(45);server(mc,TerminalSmoke::cabinetScene);}
            if(ready==155){check(mc.player.getY()>215,"reference camera on elevated platform");ModelSmoke.capture(mc,"gab10-frente");}
            if(ready==170)server(mc,p->{for(var root:dev)Cabinet.toggle(root);var b=dev[1].getBlockPos();p.connection.teleport(b.getX()+1.75,b.getY()-1.95,b.getZ()+5.85,169,0);});
            if(ready==222){check(mc.player.getY()>215,"open reference camera on elevated platform");ModelSmoke.capture(mc,"gab10-aberto");}
            if(ready==240){mc.options.hideGui=false;mc.options.fov().set(gab09Fov);System.out.println("GAB10_CLIENT_PASS");mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_CABINET_TEST"))){
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
            if(ready==80){mc.options.hideGui=true;server(mc,TerminalSmoke::cabinetScene);}
            if("1".equals(System.getenv("NEXUS_THERMAL_TEST"))){
                if(ready==135)server(mc,p->{
                    var r=ThermalGrid.read(dev[1],false);
                    if(!dev[0].running || !dev[1].running || r.capacity()!=3600 || r.bonus()!=15)throw new AssertionError(r);
                    System.out.println("THERMAL_PASS "+r);
                });
                if(ready==165)ModelSmoke.capture(mc,"nexus-central24");
                if(ready==195){mc.options.hideGui=false;mc.level.disconnect();mc.stop();}
                return;
            }
            if(ready==155)ModelSmoke.capture(mc,"nexus-gabinetes23b");
            if(ready==175)server(mc,p->{
                var b=dev[1].getBlockPos();
                p.connection.teleport(b.getX()+1,b.getY()-2,b.getZ()+3.74,180,2);
            });
            if(ready==222)ModelSmoke.capture(mc,"nexus-fechado23b");
            if(ready==234)server(mc,p->{
                Cabinet.toggle(dev[1]);
                var drive=(Device)p.serverLevel().getBlockEntity(dev[1].getBlockPos().below());
                Storage.get(p.serverLevel()).eject(drive,1);
                var b=dev[1].getBlockPos();
                p.connection.teleport(b.getX()+1.46,b.getY()-2,b.getZ()+3.77,171,2);
            });
            if(ready==282)ModelSmoke.capture(mc,"nexus-aberto23b");
            if(ready==302){mc.options.hideGui=false;System.out.println("CABINET_PASS");mc.level.disconnect();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_RACK_TEST"))){
            if(ready==80){
                mc.options.hideGui=true;
                server(mc,TerminalSmoke::rackScene);
            }
            if(ready==155)ModelSmoke.capture(mc,"nexus-servidores14");
            if(ready==175)server(mc,p->p.connection.teleport(dev[0].getBlockPos().getX()+0.22,dev[0].getBlockPos().getY()-1,dev[0].getBlockPos().getZ()-1.52,-9,4));
            if(ready==215)ModelSmoke.capture(mc,"nexus-interno14");
            if(ready==224)server(mc,TerminalSmoke::coolingScene);
            if(ready==265)ModelSmoke.capture(mc,"nexus-resfriamento14");
            if(ready==286){
                mc.options.hideGui=false;
                System.out.println("TERMINAL_PASS server rack scene");mc.level.disconnect();mc.stop();
            }
            return;
        }
        if(ready==80){server(mc,TerminalSmoke::setup);return;}
        if(ready<100)return;
        if(ready==100 && !(mc.screen instanceof TerminalScreen) && ticks<700){ready=99;return;}
        if(!(mc.screen instanceof TerminalScreen screen)){
            if(ready>=590 && ready<603)return;
            if(ready>=228 && ready<240)return;
            if(ready>=690 && ready<705)return;
            if(ready>=737 && ready<751)return;
            if(ready>=766){if(ready==774){System.out.println("TERMINAL_PASS face, block, deposit, withdrawal, order, manual craft, provider, 64K to 16K");mc.level.disconnect();mc.stop();}return;}
            throw new AssertionError("screen "+mc.screen+" tick "+ready);
        }
        ui=screen;
        var menu=ui.getMenu();
        switch(ready){
            case 100->{
                check(menu.amount(0)==12 && menu.craftable(2),"stock");
                ModelSmoke.capture(mc,"terminal-real");click(14,71,1);
            }
            case 108->{check(menu.amount(0)==6 && menu.getCarried().getCount()==6,"withdraw");click(16,71,0);}
            case 116->{check(menu.amount(0)==12,"deposit");click(50,72,0);}
            case 122->{ModelSmoke.capture(mc,"pedido-real");ui.keyPressed(257,0,0);}
            case 128->{check(menu.val(TerminalMenu.TAB)==3,"queue");ModelSmoke.capture(mc,"fila-real");}
            case 134->{click(30,31,0);}
            case 161->{check(menu.amount(2)==4,"real delivery");click(91,31,0);}
            case 167->{if(plugin==null)click(16,72,0);else transfer(mc,"minecraft:oak_planks");}
            case 171->{if(plugin==null)click(194,76,1);}
            case 174->{if(plugin==null)click(139,71,0);}
            case 177->{
                check(menu.item(36).is(Items.OAK_PLANKS),"manual grade");
                ModelSmoke.capture(mc,"bancada-real");click(282,95,0);
            }
            case 182->{check(menu.getCarried().is(Items.OAK_PLANKS),"craft cursor");click(16,200,0);}
            case 184->{check(menu.item(94).is(Items.OAK_LOG),"refill");click(290,52,1);}
            case 187->{check(menu.item(27).isEmpty() && menu.item(67).is(Items.OAK_PLANKS),"manual result");click(180,30,0);}
            case 192->drag(0,16,200,195,76,195,96);
            case 196->check(menu.getCarried().isEmpty(),"ghost return");
            case 199->{check(menu.item(36).is(Items.STICK),"teach");click(220,149,0);}
            case 202->click(30,71,0);
            case 206->{
                check(menu.val(TerminalMenu.INSTALLED)==1,"installed");
                ModelSmoke.capture(mc,"padrao-real");click(192,74,0);
            }
            case 213->{check(menu.item(36).is(Items.OAK_PLANKS),"nested "+menu.item(36)+" "+menu.item(27)+" "+menu.getCarried());click(253,54,0);}
            case 220->{check(menu.item(36).is(Items.STICK),"back");click(298,11,0);}
            case 228->{ui.onClose();server(mc,p->{
                check(disk.find(new ItemStack(Items.OAK_LOG)).count==10 && disk.find(new ItemStack(Items.OAK_PLANKS)).count==4,"disk");
                check(dev[4].recipes.size()==2 && disk.find(new ItemStack(Nexus.ITEMS_REF.get("blank_pattern").get())).count==5,"provider");
                p.getInventory().setItem(16,new ItemStack(Guide.item("blank_pattern"),8));
                dev[3].use(p,ItemStack.EMPTY,Direction.UP);
            });}
            case 240->click(142,144,0);
            case 242->{check(!menu.item(136).isEmpty() && !menu.item(137).isEmpty(),"two providers");ModelSmoke.capture(mc,"maquinas-real");click(194,151,0);}
            case 244->click(32,71,0);
            case 248->{
                check(menu.val(TerminalMenu.TAB)==2 && menu.item(1).is(Items.STICK),"physical pattern block");
                check(menu.item(104).getCount()==8,"local blanks");ModelSmoke.capture(mc,"provedor-real");
            }
            case 252->drag(0,33,92,220,92);
            case 259->{check(menu.item(36).is(Items.STICK),"drag installed");click(291,53,0);}
            case 268->{
                check(menu.item(36).isEmpty(),"clear ghost");
                if(plugin==null)net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new TerminalAction(menu.containerId,menu.val(TerminalMenu.REV),"transfer",2,"nexus:core_64k"));
                else transfer(mc,"nexus:core_64k");
            }
            case 276->{
                check(menu.item(36).is(CraftDemo.K64),"64K");
                if(plugin!=null){
                    check(menu.val(TerminalMenu.INSTALLED)==0,"preview only");
                    System.out.println("DIRECT_PASS "+plugin+" bench and pattern from terminal");
                    ModelSmoke.capture(mc,plugin+"-direto");
                }else ModelSmoke.capture(mc,"nucleo64k-real");
                click(192,74,0);
            }
            case 284->{
                check(menu.item(36).is(CraftDemo.K16),"16K");
                click(229,151,0);
            }
            case 292->{
                check(menu.val(TerminalMenu.INSTALLED)==1,"16K saved");
                ModelSmoke.capture(mc,"nucleo16k-real");click(253,54,0);
            }
            case 300->{
                check(menu.item(36).is(CraftDemo.K64) && menu.val(TerminalMenu.INSTALLED)==0,"manual only");
                click(291,53,0);
            }

            case 308->{
                check(menu.item(2).is(CraftDemo.K16) && menu.item(3).isEmpty(),"provider actual "+menu.item(2)+" "+menu.val(TerminalMenu.EXPANDED));
                System.out.println("TERMINAL_PATTERN_PASS 64K to 16K, one saved, back to 64K");
                click(16,92,0);
            }
            case 314->click(283,153,0);
            case 320->{
                check(menu.getCarried().is(Nexus.ITEMS_REF.get("encoded_pattern").get()),"encoded cursor");
                click(32,198,0);
            }
            case 326->{
                check(menu.item(68).is(Nexus.ITEMS_REF.get("encoded_pattern").get()),"real pattern in inventory");
                check(menu.item(104).getCount()==6 && !menu.item(68).hasFoil(),"consumed local blanks and no glint");
                System.out.println("BLANK_PASS local slot and no glint");ModelSmoke.capture(mc,"gravado-real");
                click(90,30,0);
            }
            case 333->drag(0,16,200,194,76,214,76);
            case 342->{
                check(menu.item(94).getCount()==2 && menu.item(95).getCount()==2 && menu.getCarried().isEmpty(),
                    "left drag "+menu.item(94)+" "+menu.item(95)+" "+menu.getCarried());
                ModelSmoke.capture(mc,"arraste-real");click(290,52,0);
            }
            case 350->{
                check(menu.item(94).isEmpty() && menu.item(95).isEmpty(),"clear real");
                click(16,198,0);
            }
            case 355->drag(1,193,76,214,76,234,76);
            case 363->{
                check(menu.item(94).getCount()==1 && menu.item(95).getCount()==1 && menu.item(96).getCount()==1
                    && menu.getCarried().getCount()==1,"right drag "+menu.item(94)+" "+menu.item(95)+" "+menu.item(96)+" "+menu.getCarried());
                click(16,198,0);
            }
            case 370->click(290,52,0);
            case 380->{
                check(menu.item(67).getCount()==4,"drag conservation");
                System.out.println("TERMINAL_DRAG_PASS split, native craft result, ghost drag, encoded cursor, left distribution, right distribution, clear and conservation");
            }
            case 388->click(30,31,0);
            case 394->side(0,0);
            case 400->{check(menu.val(13)==1,"sort");side(1,0);}
            case 405->side(2,1);
            case 412->{check(menu.val(12)==2 && menu.craftable(0),"craftables");side(4,0);}
            case 419->{check(menu.val(TerminalMenu.HEIGHT)==2,"height");ModelSmoke.capture(mc,"compacto-real");side(5,0);}
            case 425->{check(menu.preferencesOpen,"prefs");ModelSmoke.capture(mc,"ajustes-real");click(24,38,0);}
            case 431->{ModelSmoke.capture(mc,"claro-real");ui.keyPressed(256,0,0);}
            case 438->{check(!menu.preferencesOpen,"prefs exit");side(3,0);}
            case 445->{System.out.println("TERMINAL_PREFS_PASS sort, filters, height, settings, theme, escape");}
            case 448->click(296,69,0);
            case 456->{check(menu.val(TerminalMenu.TAB)==TerminalMenu.TANKS && !menu.item(136).isEmpty(),"tanks "+menu.val(TerminalMenu.TAB)+" "+menu.item(136));check(menu.item(27).is(Reservoir.ssd(false)) && menu.item(28).is(Reservoir.ssd(true)) && menu.item(29).is(Reservoir.ssd(false)),"SSD symbols");
                check(ResourceIcon.of(menu.item(136),false).amount()==1000 && ResourceIcon.of(menu.item(138),false).amount()==1000,"fluid display");
                if(Reservoir.mek())check(ResourceIcon.of(menu.item(137),true).amount()==16500,"chemical display");
                System.out.println("ICONS_PASS real fluid and chemical sprites, mek="+Reservoir.mek());
                ModelSmoke.capture(mc,Reservoir.mek()?"tanques-mek":"tanques-real");click(180,30,0);}
            case 463->click(ui.modeX(1)+9,ui.modeY(1)+9,0);
            case 470->{check(menu.val(TerminalMenu.MODE)==5,"processing mode");click(16,200,0);}
            case 472->click(195,76,1);
            case 476->{check(menu.item(27).getCount()==1 && menu.getCarried().getCount()==4,"right pattern click");click(16,200,0);}
            case 480->{check(menu.getCarried().isEmpty(),"pattern cursor reset "+menu.getCarried());click(16,144,0);}
            case 484->click(283,96,0);
            case 489->{check(menu.item(36).is(Items.STICK) && !menu.item(105).isEmpty(),"manual process");click(16,144,0);}
            case 491->ui.ghostFluid(net.minecraft.world.level.material.Fluids.WATER);
            case 493->net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new TerminalAction(menu.containerId,menu.val(TerminalMenu.REV),"route",0,"next"));
            case 495->ui.ghostOutput(1,new ItemStack(Items.GOLD_NUGGET));
            case 499->{
                check(menu.val(TerminalMenu.ROUTE)==1,"top input route");
                check(menu.item(140).is(Items.GOLD_NUGGET) && ResourceIcon.of(menu.item(139),false).amount()==1000 && !menu.item(105).isEmpty(),"complex editor");
                ModelSmoke.capture(mc,"nexus-processo14");System.out.println("COMPLEX editor fluid, secondary item and pattern preview");
            }
            case 496->{check(menu.getCarried().isEmpty(),"process cursor "+menu.getCarried());ModelSmoke.capture(mc,"processo-real");System.out.println("GROUPS_PASS two providers, expand, edit, tanks, manual processing");}
            case 500->click(ui.modeX(2)+9,ui.modeY(2)+9,0);
            case 507->drag(0,34,144,194,76);
            case 515->{check(menu.val(TerminalMenu.MODE)==3 && menu.val(TerminalMenu.ALTS)>1,"stone options "+menu.val(TerminalMenu.MODE)+" "+menu.item(27)+" "+menu.getCarried());ModelSmoke.capture(mc,"corte-real");click(ui.modeX(3)+9,ui.modeY(3)+9,0);}
            case 522->drag(0,52,144,194,76);
            case 529->drag(0,70,144,214,76);
            case 536->drag(0,88,144,234,76);
            case 544->{check(menu.val(TerminalMenu.MODE)==4 && menu.item(36).is(Items.NETHERITE_SWORD),"smithing");ModelSmoke.capture(mc,"ferraria-real");System.out.println("EDITOR_PASS stonecutter and smithing");}
            case 550->{if(Reservoir.mek()){
                String id="mekanism:metallurgic_infusing/alloy/infused";
                if(plugin==null)net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new TerminalAction(menu.containerId,menu.val(TerminalMenu.REV),"transfer",2,id));
                else transfer(mc,id);
            }}
            case 564->{if(Reservoir.mek()){
                check(!menu.item(26).isEmpty() && ResourceIcon.of(menu.item(26),true).amount()==10,"chemical dose");
                ModelSmoke.capture(mc,"liga-mek");click(216,180,1);
            }}
            case 578->{if(Reservoir.mek()){
                check(menu.item(26).isEmpty() && !menu.item(36).isEmpty() && !menu.item(105).isEmpty(),"dedicated preview");
                ModelSmoke.capture(mc,"dedicada-mek");System.out.println("DOSE_PASS optional chemical");
            }}
            case 590->{ui.onClose();server(mc,p->{
                var at=dev[0].getBlockPos().east().north();
                var level=p.serverLevel();
                level.setBlockAndUpdate(at,Nexus.DEVICES.get("importer").get().defaultBlockState());
                Device bus=(Device)level.getBlockEntity(at);
                bus.owner=p.getUUID();
                bus.upgrades[0]=Guide.item("capacity_card").getDefaultInstance();
                bus.upgrades[1]=Guide.item("capacity_card").getDefaultInstance();
                bus.upgrades[2]=Guide.item("acceleration_card").getDefaultInstance();
                bus.upgrades[3]=Guide.item("acceleration_card").getDefaultInstance();
                ResourceBus.sample(bus,1,Items.IRON_INGOT.getDefaultInstance(),false);
                ResourceBus.sample(bus,2,Items.DIAMOND.getDefaultInstance(),false);
                ResourceBus.sample(bus,3,Items.COPPER_INGOT.getDefaultInstance(),false);
                ResourceBus.sample(bus,44,Items.EMERALD.getDefaultInstance(),false);
                p.getInventory().setItem(14,Items.WATER_BUCKET.getDefaultInstance());
                bus.use(p,ItemStack.EMPTY,Direction.UP);
            });}
            case 605->{check(menu.val(TerminalMenu.TAB)==TerminalMenu.BUS,"bus");click(106,144,0);}
            case 612->{check(menu.getCarried().is(Items.WATER_BUCKET),"sample");click(15,69,1);}
            case 619->{check(menu.val(TerminalMenu.MODE)==1 && menu.getCarried().is(Items.WATER_BUCKET),"ghost fluid");click(106,144,0);}
            case 627->{check(menu.getCarried().isEmpty(),"sample back");ModelSmoke.capture(mc,"filtro-real");click(15,69,1);}
            case 635->{check(menu.item(0).isEmpty(),"filter cleared");ui.busGhost(net.minecraft.world.level.material.Fluids.LAVA);}
            case 644->{check(menu.val(TerminalMenu.MODE)==1 && !menu.item(0).isEmpty(),"viewer filter");System.out.println("BUS_PASS filter, cursor preserved, clear, ghost");}
            case 650->ui.mouseScrolled(ui.getGuiLeft()+26,ui.getGuiTop()+70,0,-1);
            case 657->ui.mouseScrolled(ui.getGuiLeft()+26,ui.getGuiTop()+70,0,-1);
            case 665->{check(menu.val(TerminalMenu.PAGE)==2 && menu.item(26).is(Items.EMERALD),"scroll last filter");ModelSmoke.capture(mc,"rolagem-real");click(191,49,0);}
            case 673->{check(!menu.item(27).isEmpty(),"protect used slots");click(160,105,0);}
            case 681->click(191,49,0);
            case 689->{check(menu.val(12)==27 && menu.val(14)==32,"capacity downgrade");System.out.println("SCROLL_PASS 45 slots, last row, protected removal");ui.onClose();
                server(mc,p->{p.getInventory().setItem(9,new ItemStack(Items.COAL,4));dev[7].fuel=300000;dev[7].use(p,ItemStack.EMPTY,Direction.UP);});}
            case 706->{check(menu.val(TerminalMenu.TAB)==TerminalMenu.GENERATOR,"generator screen");click(16,145,0);}
            case 713->click(20,39,1);
            case 720->{check(menu.getCarried().getCount()==3,"single coal");click(20,39,0);}
            case 728->{check(menu.getCarried().isEmpty() && menu.val(7)>0 && ((menu.val(1)&65535)+(menu.val(2)<<16))>330000,"generator exchange");ModelSmoke.capture(mc,"gerador-real");System.out.println("GENERATOR_PASS coal, FE, screen");}
            case 736->{ui.onClose();server(mc,p->{
                var cable=(Device)p.serverLevel().getBlockEntity(dev[0].getBlockPos().east());
                cable.use(p,Guide.item("smart_module").getDefaultInstance(),Direction.UP);
                cable.use(p,Guide.item("analyzer").getDefaultInstance(),Direction.UP);
            });}
            case 754->{
                check(menu.val(TerminalMenu.TAB)==TerminalMenu.ANALYZER && menu.val(2)==8 && menu.val(4)>0 && menu.val(7)==1,"analyzer");
                ModelSmoke.capture(mc,"analisador-real");
                server(mc,p->{
                    var cable=(Device)p.serverLevel().getBlockEntity(dev[0].getBlockPos().east());
                    check(cable.localLoad>0 && cable.readout().contains("canais"),"smart readout");
                    System.out.println("ANALYZER_PASS "+cable.readout());
                });
            }
            case 765->ui.onClose();
        }
    }
}
