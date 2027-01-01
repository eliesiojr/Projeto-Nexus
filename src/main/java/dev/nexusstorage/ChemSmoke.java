package dev.nexusstorage;
import mekanism.api.*;
import mekanism.api.chemical.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
final class ChemSmoke {
    static void infuser(net.minecraft.gametest.framework.GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new net.minecraft.core.BlockPos(2,2,2));
        var network=new Device[5];
        var coords=java.util.List.of(pos,pos.east(),pos.west(),pos.above(),pos.below());
        var types=java.util.List.of("controller","drive","mini_rack","provider","generator");
        for(int i=0;i<types.size();i++){
            level.setBlockAndUpdate(coords.get(i),Nexus.DEVICES.get(types.get(i)).get().defaultBlockState());
            network[i]=(Device)level.getBlockEntity(coords.get(i));
        }
        network[4].fuel=100000;network[0].activeUntil=level.getGameTime()+15;
        var drive=network[1];var rack=network[2];var provider=network[3];
        rack.module=Guide.item("compute_basic").getDefaultInstance();
        var disk=Storage.get(level).insert(drive,0,Nexus.DISKS.getFirst().get().getDefaultInstance());
        var at=pos.above(2);
        var key=net.minecraft.resources.ResourceLocation.parse("mekanism:metallurgic_infuser");
        level.setBlockAndUpdate(at,net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(key).defaultBlockState());
        var inf=(mekanism.common.tile.machine.TileEntityMetallurgicInfuser)level.getBlockEntity(at);
        for(var type:java.util.List.of(mekanism.common.lib.transmitter.TransmissionType.ITEM,mekanism.common.lib.transmitter.TransmissionType.CHEMICAL)){
            var config=inf.getConfig().getConfig(type);
            for(var side:mekanism.api.RelativeSide.values()){
                config.setDataType(type==mekanism.common.lib.transmitter.TransmissionType.ITEM?
                    mekanism.common.tile.component.config.DataType.INPUT_OUTPUT:mekanism.common.tile.component.config.DataType.INPUT,side);
                inf.getConfig().sideChanged(type,side);
            }
        }
        inf.getEnergyContainer().setEnergy(inf.getEnergyContainer().getMaxEnergy());
        var g=Grid.scan(drive);
        var recipe=level.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("mekanism:metallurgic_infusing/alloy/infused")).orElseThrow();
        var id=Infusion.pattern(g,recipe.value());
        var task=MachinePattern.decode(id);
        h.assertTrue(task!=null && task.dose==10,"read infuser recipe "+id);
        var input=Storage.encode(task.parts.getFirst().copyWithCount(3),level);
        disk.put(input);provider.recipes.add(id);
        drive.bays[1]=Infusion.icon(task.chemical,10);
        h.assertTrue(Manufacturing.order(g,id,2).contains("Faltam") && rack.recipes.isEmpty(),"cumulative demand");
        h.assertTrue(Manufacturing.order(g,id,1).startsWith("Pedido aceito"),"chemical order");
        h.runAfterDelay(50,()->{
            h.assertTrue(Infusion.available(Grid.scan(drive),task.chemical)==0 && rack.sent==1 && rack.delivered==10,"chemical dispatch "+rack.sent+"/"+rack.delivered);
        });
        h.runAfterDelay(310,()->{
            h.assertTrue(rack.recipes.isEmpty() && disk.find(task.product)!=null,"chemical result "+rack.sent+"/"+rack.delivered);
            System.out.println("INFUSION_PASS real infuser with chemical");
            Storage.get(level).eject(drive,1);
            var port=level.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(),at,net.minecraft.core.Direction.DOWN);
            h.assertTrue(port.insertChemical(new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(task.chemical),10),Action.EXECUTE).isEmpty(),"prime dedicated");
            var dedicated=MachinePattern.encode(task.parts.toArray(ItemStack[]::new),task.product);
            provider.recipes.clear();provider.recipes.add(dedicated);
            inf.getEnergyContainer().setEnergy(inf.getEnergyContainer().getMaxEnergy());
            h.assertTrue(Manufacturing.order(Grid.scan(drive),dedicated,1).startsWith("Pedido aceito"),"dedicated order");
        });
        h.runAfterDelay(630,()->{
            h.assertTrue(rack.recipes.isEmpty() && disk.find(task.product).count==2,"dedicated output");
            System.out.println("DEDICATED_PASS real infuser, external supply, no chemical SSD");
            h.succeed();
        });
    }
    static void demo(ItemStack target){
        var gas=MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:oxygen"));
        new ChemicalCell(target).setChemicalInTank(0,new ChemicalStack(gas,16500));
    }
    static void check(Device d,ServerLevel level,Grid grid,Device input,Device output){
        var hydrogen=MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:hydrogen"));
        var source=Reservoir.ssd(true).getDefaultInstance();
        var sample=new ChemicalStack(hydrogen,65000);
        var port=source.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.item());
        if(port.insertChemical(sample,Action.SIMULATE).getAmount()!=1000 || !port.getChemicalInTank(0).isEmpty()
            || port.insertChemical(sample,Action.EXECUTE).getAmount()!=1000)throw new AssertionError("chemical simulation");
        if(!Reservoir.exchange(new Reservoir.Port(d,1,false,d.bays[1]),source,false).isEmpty())throw new AssertionError("fluid SSD accepted hydrogen");
        var empty=Reservoir.exchange(new Reservoir.Port(d,2,true,d.bays[2]),source,false);
        d.bays[2]=ItemStack.parseOptional(level.registryAccess(),(net.minecraft.nbt.CompoundTag)d.bays[2].save(level.registryAccess()));
        if(empty.isEmpty() || new ChemicalCell(d.bays[2]).getChemicalInTank(0).getAmount()!=64000)throw new AssertionError("chemical save");
        var full=Reservoir.exchange(new Reservoir.Port(d,2,true,d.bays[2]),empty,true);
        if(full.isEmpty() || new ChemicalCell(full).getChemicalInTank(0).getAmount()!=64000 || !new ChemicalCell(d.bays[2]).getChemicalInTank(0).isEmpty())throw new AssertionError("chemical drain "+full+" full="+ChemicalCell.describe(full)+" tank="+ChemicalCell.describe(d.bays[2])+" source="+ChemicalCell.describe(empty));
        var basic=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("mekanism:basic_chemical_tank")).getDefaultInstance();
        var external=basic.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.item());
        if(external==null || !external.insertChemical(new ChemicalStack(hydrogen,1000),Action.EXECUTE).isEmpty())
            throw new AssertionError("external tank setup");
        var drained=Reservoir.exchange(new Reservoir.Port(d,2,true,d.bays[2]),basic,false);
        if(drained.isEmpty() || new ChemicalCell(d.bays[2]).getChemicalInTank(0).getAmount()!=1000)
            throw new AssertionError("external to Nexus");
        var filled=Reservoir.exchange(new Reservoir.Port(d,2,true,d.bays[2]),drained,true);
        if(filled.isEmpty() || filled.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.item()).getChemicalInTank(0).getAmount()!=1000
            || !new ChemicalCell(d.bays[2]).getChemicalInTank(0).isEmpty())throw new AssertionError("Nexus to external tank");
        var block=filled.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.item());
        for(var bus:java.util.List.of(input,output))bus.upgrades[5]=Guide.item("chemical_card").getDefaultInstance();
        if(!ResourceBus.sample(input,filled,true) || !ResourceBus.sample(output,filled,true)
            || !ChemicalBus.transfer(grid,input,block) || !block.getChemicalInTank(0).isEmpty()
            || !ChemicalBus.transfer(grid,output,block) || block.getChemicalInTank(0).getAmount()!=1000)
            throw new AssertionError("filtered chemical transfer");
        System.out.println("CHEM_BUS_PASS filtered chemical import and export");
        // Route through the real capability of a placed Mekanism tank, including its side rules.
        var pos=d.getBlockPos().above();
        if(!level.isEmptyBlock(pos))throw new AssertionError("expected empty test position");
        for(boolean chemical:new boolean[]{false,true}){
            var key=net.minecraft.resources.ResourceLocation.parse(chemical?"mekanism:basic_chemical_tank":"mekanism:basic_fluid_tank");
            var tankBlock=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(key);
            level.setBlockAndUpdate(pos,tankBlock.defaultBlockState());
            var filter=chemical?filled.copy():net.minecraft.world.item.Items.WATER_BUCKET.getDefaultInstance();
            if(chemical && !ChemicalBus.transfer(grid,input,block))throw new AssertionError("prime hydrogen");
            for(boolean send:new boolean[]{true,false}){
                if(chemical){
                    var tile=(mekanism.common.tile.TileEntityChemicalTank)level.getBlockEntity(pos);
                    var type=mekanism.common.lib.transmitter.TransmissionType.CHEMICAL;
                    var config=tile.getConfig().getConfig(type);
                    for(var side:mekanism.api.RelativeSide.values()){
                        config.setDataType(send?mekanism.common.tile.component.config.DataType.INPUT:mekanism.common.tile.component.config.DataType.OUTPUT,side);
                        tile.getConfig().sideChanged(type,side);
                    }
                }
                boolean moved=false;
                for(var face:net.minecraft.core.Direction.values()){
                    var bus=new Device(pos.relative(face),Nexus.DEVICES.get(send?"exporter":"importer").get().defaultBlockState());
                    bus.face=face.getOpposite();bus.upgrades[4]=Guide.item("fluid_card").getDefaultInstance();
                    boolean accepted=ResourceBus.sample(bus,filter,true);
                    if(chemical){
                        var test=level.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(),pos,face);
                        System.out.println("CHEM_SIDE "+face+" filter="+accepted+" kind="+bus.kinds[0]+" stored="+ChemicalCell.describe(d.bays[2])+" cap="+test+" rejected="+(test==null?-1:test.insertChemical(new ChemicalStack(hydrogen,1000),Action.SIMULATE).getAmount()));
                    }
                    if(chemical && accepted){
                        var resource=ProcessResource.of(d.bays[2]);
                        if(!send)resource=new ProcessResource(true,net.minecraft.resources.ResourceLocation.parse("mekanism:hydrogen"),1000);
                        if(resource!=null && resource.transfer(grid,pos,face,1000,!send)==1000){moved=true;break;}
                    }else if(accepted && ResourceBus.move(grid,bus)){moved=true;break;}
                }
                if(!moved)throw new AssertionError("placed tank "+key+" export="+send);
            }
            if(chemical && !ChemicalBus.transfer(grid,output,block))throw new AssertionError("recover hydrogen");
            level.removeBlock(pos,false);
            System.out.println("PLACED_PASS "+key+" export and import");
        }
        System.out.println("TANK_PASS basic chemical tank roundtrip");
        System.out.println("CHEM_PASS Mekanism hydrogen 64000, limit, simulation, transfer, persistence");
    }
}
