package dev.nexusstorage;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

@Mod(Nexus.ID)
public final class Nexus {
    public static final String ID = "nexus";

    static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
    static final Supplier<net.minecraft.world.inventory.MenuType<ThermalMenu>> THERMAL=MENUS.register("thermal",()->
        new net.minecraft.world.inventory.MenuType<>(ThermalMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final Supplier<net.minecraft.world.inventory.MenuType<TerminalMenu>> TERMINAL=MENUS.register("terminal",()->
        new net.minecraft.world.inventory.MenuType<>(TerminalMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final Supplier<net.minecraft.world.inventory.MenuType<ViewerMenu>> VIEWER=MENUS.register("pattern_import",()->
        new net.minecraft.world.inventory.MenuType<>(ViewerMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
    static final DeferredItem<GuideItem> MANUAL=ITEMS.register("manual",()->new GuideItem(new Item.Properties().stacksTo(1)));
    static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,ID);
    static final Map<String,DeferredBlock<DeviceBlock>> DEVICES = new LinkedHashMap<>();
    static final List<DeferredItem<Item>> DISKS = new ArrayList<>();
    static final Map<String,DeferredItem<Item>> ITEMS_REF = new HashMap<>();
    static final String[] SIZES = "1k 4k 16k 64k 256k 1m 4m 16m 64m 256m".split(" ");
    static final Supplier<BlockEntityType<Device>> DEVICE = TYPES.register("device", () ->
        BlockEntityType.Builder.of(Device::new, DEVICES.values().stream().map(Supplier::get)
            .toArray(DeviceBlock[]::new)).build(null));

    public Nexus(IEventBus bus) {
        Progression.register();
        for(String name:"formation_plane annihilation_plane stock_interface level_emitter circuit_press controller server_rack storage_rack storage_shelf compute_shelf link_hub data_switch heat_sink cooling_plant demineralizer pg_mixer pg25_mixer pg25_casing pg25_water_port pg25_concentrate_port pg25_output_port pg25_energy_port pg25_tower_small pg25_tower_medium pg25_tower_large pg25_tower_casing pg25_tower_makeup pg25_tower_energy pg25_tower_dual pg25_dual_pipe mixing_tower tower_casing range_booster dimensional_relay chiller coolant_pipe pump radiator cable_copper cable_cat5 cable_cat6 cable_cat7 cable_cat8 cable_fiber cable_advanced cable_quantum drive terminal terminal_face generator mini_rack provider provider_face fabricator patterns patterns_face external importer exporter".split(" ")) {
            var block = BLOCKS.<DeviceBlock>registerBlock(name,p->name.startsWith("cable_")?new Cable(name,p):
                name.endsWith("_face")?new ScreenPlate(name.substring(0,name.length()-5),p):
                Set.of("importer","exporter","external").contains(name)?new ScreenPlate(name,p):
                name.endsWith("_shelf")||name.equals("drive")?new Chassis.Shelf(name,p):
                name.equals("storage_rack")?new Chassis.CabinetPart(name,p):
                name.equals(Pg25Tower.CASING)?new Chassis.VTowerCasing(name,p):name.equals(Pg25Mixer.CASING)?new Chassis.MixerCasing(name,p):name.equals("tower_casing")?new Chassis.TowerWall(name,p):name.equals("controller")?new Chassis.Adaptive(name,p):
                name.equals("level_emitter")?new Chassis.Signal(name,p):
                name.equals("data_switch")?new DataSwitch(name,p):
                (name.equals("coolant_pipe")||name.equals(Pg25Tower.PIPE))?new CoolantPipe(name,p):name.equals("server_rack")?new ServerRack(name,p):name.equals("mini_rack")?new Chassis.Rack(name,p):new Chassis(name,p),
                BlockBehaviour.Properties.of().strength(2.5f,6).noOcclusion().pushReaction(PushReaction.BLOCK));
            DEVICES.put(name,block);
            ITEMS.registerSimpleBlockItem(block);
        }
        for(String size:SIZES) {
            ITEMS_REF.put("core_"+size,ITEMS.registerSimpleItem("core_"+size));
            DISKS.add(ITEMS.registerSimpleItem("ssd_"+size,new Item.Properties().stacksTo(1)));
        }
        for(String name:"analyzer smart_module energy_card_1 energy_card_2 energy_card_3 energy_card_4 capacity_card acceleration_card fluid_card chemical_card case blank_pattern compute_basic logic calculation engineering alloy photonic crystal ceramic quantum singular".split(" "))
            ITEMS_REF.put(name,ITEMS.registerSimpleItem(name));
        ITEMS_REF.put("encoded_pattern",ITEMS.register("encoded_pattern",()->new Item(new Item.Properties().stacksTo(1)){@Override public boolean isFoil(ItemStack stack){return false;}}));
        ITEMS_REF.put("reservoir",ITEMS.registerSimpleItem("reservoir",new Item.Properties().stacksTo(1)));
        for(String id:List.of("fluid_ssd","chemical_ssd"))ITEMS_REF.put(id,ITEMS.registerSimpleItem(id,new Item.Properties().stacksTo(1)));
        ITEMS.register("wireless_terminal",()->new WirelessTerminal(new Item.Properties().stacksTo(1)));
        ThermalFluids.register(bus);
        for(var type:ServerRack.TYPES)for(int i=1;i<=6;i++){
            String id=type+"_"+i;
            ITEMS_REF.put(id,ITEMS.registerSimpleItem(id));
        }
        Reservoir.TYPES.register(bus);
        bus.addListener(SavePattern::register);
        bus.addListener(TerminalAction::register);
        MENUS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register("nexus",()->CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.literal("Nexus"))
            .icon(()->MANUAL.get().getDefaultInstance())
            .displayItems((params,out)->Guide.keys().stream().filter(id->!id.equals("encoded_pattern")&&!id.equals("storage_rack")&&!id.equals("storage_shelf")).forEach(id->out.accept(Guide.item(id)))).build());
        TABS.register(bus);
        TYPES.register(bus);
        bus.addListener(Nexus::capabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Nexus::protect);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Nexus::smartReadout);
    }
    static void smartReadout(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || p.tickCount%10!=0 || p.containerMenu!=p.inventoryMenu)return;
        var hit=p.pick(p.blockInteractionRange(),1,false);
        if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK || !(hit instanceof net.minecraft.world.phys.BlockHitResult b))return;
        if(p.level().getBlockEntity(b.getBlockPos()) instanceof Device d && d.smart && d.cable()>0 && d.owner.equals(p.getUUID()))
            Device.tell(p,d.readout());
    }
    static void protect(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event){
        if(event.getLevel().getBlockEntity(event.getPos()) instanceof Device d
                && !d.owner.equals(event.getPlayer().getUUID()) && !event.getPlayer().hasPermissions(2))
            event.setCanceled(true);
    }
    static int tier(ItemStack stack) {
        for(int i=0;i<DISKS.size();i++) if(stack.is(DISKS.get(i).get())) return i;
        return -1;
    }
    static void capabilities(RegisterCapabilitiesEvent e) {
        Reservoir.register(e);
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK,DEVICE.get(),(device,side)->Pg25Tower.part(device.kind)?Pg25Tower.fluid(device,side):Pg25Tower.isTower(device.kind)?null:Pg25Mixer.part(device.kind)?Pg25Mixer.fluid(device,side):device.is(Pg25Mixer.ID)?null:device.thermal);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,DEVICE.get(),(device,side)->device.thermal==null?null:device.thermal.items);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DEVICE.get(),
            (device,side)->Pg25Tower.part(device.kind)?Pg25Tower.energy(device,side):Pg25Tower.isTower(device.kind)?null:Pg25Mixer.part(device.kind)?Pg25Mixer.energy(device,side):device.is(Pg25Mixer.ID)?null:device.modularFront()?Cabinet.energy(device,side):(device.is("controller") || device.is("circuit_press") || ThermalProcess.processor(device.kind)) ? device.power : device.cable()>0 && EnergyRoute.rate(device.module)>0 ? device.energy : null);
    }
}
