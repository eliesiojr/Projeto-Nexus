package dev.nexusstorage;

import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Opt-in check for the development client, excluded from release jars. */
@EventBusSubscriber(modid=Nexus.ID,value=Dist.CLIENT)
public final class ModelSmoke {
    static boolean done;
    static int frames;
    static GuideScreen screen;
    static TerminalPreview preview;
    static CraftScreen sim;
    static void click(int x,int y){
        if(!sim.mouseClicked((sim.width-314)/2+x,(sim.height-224)/2+y,0))throw new AssertionError("missed "+x+","+y);
    }
    static void capture(Minecraft mc,String file){
        net.minecraft.client.Screenshot.grab(mc.gameDirectory,file+".png",mc.getMainRenderTarget(),m->System.out.println(m.getString()));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        if("1".equals(System.getenv("NEXUS_TERMINAL_TEST"))){
            try{TerminalSmoke.tick(mc);}catch(Throwable t){System.out.println("TERMINAL_FAILED "+t);t.printStackTrace();mc.stop();}
            return;
        }
        if(System.getenv("NEXUS_VIEWER_TEST")!=null){
            try{ViewerSmoke.tick(mc);}catch(Throwable t){System.out.println("VIEWER_FAILED "+t);t.printStackTrace();mc.stop();}
            return;
        }
        if("play".equals(System.getenv("NEXUS_CRAFT_DEMO"))){
            if(sim==null && mc.isGameLoadFinished() && mc.getOverlay()==null){
                sim=new CraftScreen(mc.screen);
                mc.setScreen(sim);
                System.out.println("NEXUS_SIMULATOR_READY");
            }
            return;
        }
        if("1".equals(System.getenv("NEXUS_CRAFT_DEMO")) && mc.isGameLoadFinished() && mc.getOverlay()==null){
            try{
                if(sim==null){sim=new CraftScreen(null);mc.setScreen(sim);}
                switch(++frames){
                    case 8->capture(mc,"terminal05");
                    case 11->click(15,72);
                    case 14->click(282,91);
                    case 16->{
                        if(sim.demo.quantity!=1001)throw new AssertionError("+1000");
                        click(282,129);
                    }
                    case 18->{
                        if(sim.demo.quantity!=1)throw new AssertionError("-1000");
                        sim.charTyped('6',0);sim.charTyped('4',0);
                    }
                    case 22->{
                        if(sim.demo.quantity!=64)throw new AssertionError("typing "+sim.demo.quantity);
                        capture(mc,"pedido05");
                    }
                    case 24->click(15,72);
                    case 27->click(206,193);
                    case 32->capture(mc,"plano05");
                    case 36->click(45,192);
                    case 39->{
                        if(sim.demo.active() || sim.demo.saved.size()!=3)throw new AssertionError("encoding must not order");
                        click(262,192);
                    }
                    case 49->capture(mc,"fila05");
                    case 53->click(219,171);
                    case 58->{if(!sim.demo.paused)throw new AssertionError("pause");click(220,171);}
                    case 70->click(240,12);
                    case 164->{
                        if(sim.demo.active() || sim.demo.stock.getOrDefault(net.minecraft.world.item.Items.DIAMOND_SWORD,0)!=1)
                            throw new AssertionError("delivery");
                        capture(mc,"entrega05");
                    }
                    case 167->click(217,171);
                    case 174->capture(mc,"estoque05");
                    case 176->sim.mouseClicked((sim.width-314)/2+15,(sim.height-224)/2+72,2);
                    case 179->{
                        if(sim.page!=0 || sim.demo.product!=0)throw new AssertionError("middle click");
                        click(30,31);
                    }
                    case 183->click(33,72);
                    case 187->click(205,192);
                    case 192->capture(mc,"forno05");
                    case 197->{
                        if(sim.demo.product!=1 || sim.page!=1)throw new AssertionError("pickaxe");
                        click(30,31);
                    }
                    case 199->click(33,72);
                    case 201->{sim.charTyped('2',0);sim.charTyped('*',0);sim.charTyped('8',0);sim.keyPressed(257,0,0);}
                    case 204->{
                        if(sim.demo.quantity!=16 || sim.page!=1)throw new AssertionError("formula");
                        click(224,192);
                    }
                    case 208->{
                        if(!sim.demo.preview().missing().isEmpty())throw new AssertionError("test refill");
                        click(30,31);
                    }
                    case 211->click(15,72);
                    case 214->{
                        if(sim.demo.stock.get(net.minecraft.world.item.Items.DIAMOND_SWORD)!=0)throw new AssertionError("withdraw");
                        click(15,145);
                    }
                    case 217->{
                        if(sim.demo.stock.get(net.minecraft.world.item.Items.DIAMOND_SWORD)!=1)throw new AssertionError("deposit");
                        sim.mouseClicked((sim.width-314)/2+158,(sim.height-224)/2+71,1);
                    }
                    case 220->{
                        if(sim.demo.stock.get(net.minecraft.world.item.Items.DIAMOND)!=2)throw new AssertionError("half stack");
                        click(15,145);
                    }
                    case 223->click(270,31);
                    case 226->capture(mc,"historico05");
                    case 229->click(215,119);
                    case 233->capture(mc,"consulta05");
                    case 236->click(46,143);
                    case 239->{
                        if(sim.viewed.item()!=net.minecraft.world.item.Items.STICK || sim.draft!=null)throw new AssertionError("read-only sticks");
                        capture(mc,"graveto05");
                        click(46,101);
                    }
                    case 242->{
                        if(sim.viewed.item()!=net.minecraft.world.item.Items.OAK_PLANKS)throw new AssertionError("read-only plank");
                        click(36,192);
                    }
                    case 245->click(36,192);
                    case 248->{
                        if(sim.viewed.item()!=net.minecraft.world.item.Items.DIAMOND_SWORD || sim.demo.saved.size()!=3)throw new AssertionError("back");
                        click(231,170);
                    }
                    case 251->capture(mc,"molde05");
                    case 254->click(40,70);
                    case 257->click(45,140);
                    case 260->{
                        if(sim.draft.match()!=null)throw new AssertionError("invalid recipe accepted");
                        click(40,70);
                    }
                    case 262->click(45,160);
                    case 264->{
                        if(sim.draft.match().item()!=net.minecraft.world.item.Items.IRON_SWORD)throw new AssertionError("edit");
                        capture(mc,"editado05");
                    }
                    case 266->click(231,153);
                    case 269->{
                        if(sim.demo.goal()!=net.minecraft.world.item.Items.IRON_PICKAXE || !sim.demo.products.contains(net.minecraft.world.item.Items.IRON_SWORD))throw new AssertionError("separate goal");
                        click(30,31);
                    }
                    case 272->click(150,31);
                    case 274->click(209,171);
                    case 276->capture(mc,"branco05");
                    case 279->click(128,31);
                    case 282->click(153,119);
                    case 285->{
                        if(sim.viewed.item()!=CraftDemo.K64)throw new AssertionError("64K");
                        capture(mc,"nucleo64k05");click(24,99);
                    }
                    case 288->{
                        if(sim.viewed.item()!=CraftDemo.K16)throw new AssertionError("16K");
                        capture(mc,"nucleo16k05");click(225,149);
                    }
                    case 291->capture(mc,"salvo16k05");
                    case 294->click(45,192);
                    case 297->{
                        if(sim.viewed.item()!=CraftDemo.K64 || !sim.demo.saved.contains(sim.demo.book.get(CraftDemo.K16)) || sim.demo.active())throw new AssertionError("nested save");
                        click(150,31);
                    }
                    case 299->click(207,148);
                    case 301->click(43,97);
                    case 303->{capture(mc,"provedor05");click(227,194);}
                    case 306->click(123,187);
                    case 309->click(230,133);
                    case 312->click(230,133);
                    case 315->{
                        var list=new java.util.ArrayList<>(sim.demo.saved);
                        if(list.get(1).item()!=net.minecraft.world.item.Items.STICK || list.get(1).inputs().getFirst().item()!=net.minecraft.world.item.Items.BIRCH_PLANKS || list.get(2).item()!=net.minecraft.world.item.Items.DIAMOND_SWORD)
                            throw new AssertionError("slot changed");
                        click(76,31);
                    }
                    case 318->click(70,72);
                    case 321->click(193,76);
                    case 324->{
                        capture(mc,"bancada05");click(282,96);
                    }
                    case 327->{
                        if(sim.demo.stock.get(net.minecraft.world.item.Items.OAK_LOG)!=6 || sim.demo.stock.get(net.minecraft.world.item.Items.OAK_PLANKS)!=6)throw new AssertionError("manual bench");

                        click(30,31);
                    }
                    case 330->click(202,191);
                    case 333->click(202,191);
                    case 336->click(15,72);
                    case 339->sim.keyPressed(257,0,0);
                    case 342->{
                        if(!sim.demo.active() || sim.page!=2 || sim.demo.saved.size()!=3)throw new AssertionError("direct order");
                        System.out.println("NEXUS_CLIENT_PASS direct Enter order, grid, middle click, half stack, typing, Enter, refill, pause, delivery, furnace, history, read-only nested patterns, independent editor, 64K to 16K and back, stable provider slot, manual bench");
                        mc.stop();
                    }
                }
            }catch(Throwable ex){System.out.println("NEXUS_CLIENT_FAILED "+ex);ex.printStackTrace();mc.stop();}
            return;
        }
        if("1".equals(System.getenv("NEXUS_PREVIEW_ICONS")) && mc.isGameLoadFinished() && mc.getOverlay()==null){
            if(preview==null){preview=new TerminalPreview();mc.setScreen(preview);}
            if(++frames==16 || frames==36)net.minecraft.client.Screenshot.grab(mc.gameDirectory,
                preview.light?"terminal-light.png":"terminal-dark.png",mc.getMainRenderTarget(),m->System.out.println(m.getString()));
            if(frames==23)preview.light=true;
            if(frames>=56)mc.stop();
            return;
        }
        if(!"1".equals(System.getenv("NEXUS_CHECK_MODELS")) || !mc.isGameLoadFinished() || mc.getOverlay()!=null)return;
        if(done){
            if(++frames==4 && screen!=null)screen.mouseClicked((screen.width-316)/2+46,(screen.height-222)/2+169,0);
            if(frames==7 && screen!=null)screen.mouseClicked((screen.width-316)/2+44,(screen.height-222)/2+70,0);
            if(frames==12)net.minecraft.client.Screenshot.grab(mc.gameDirectory,"nexus-rack13.png",mc.getMainRenderTarget(),m->System.out.println(m.getString()));
            if(frames==17 && screen!=null)screen.mouseClicked((screen.width-316)/2+196,(screen.height-222)/2+150,0);
            if(frames==27)net.minecraft.client.Screenshot.grab(mc.gameDirectory,"nexus-receita13.png",mc.getMainRenderTarget(),m->System.out.println(m.getString()));
            if(frames>=47)mc.stop();
            return;
        }
        done=true;
        try{
            var random=RandomSource.create(123);
            var missing=mc.getModelManager().getMissingModel();
            int count=0,items=0;
            for(var entry:Nexus.DEVICES.values()){
                var s=entry.get().defaultBlockState();
                var model=mc.getBlockRenderer().getBlockModel(s);
                if(model==missing)throw new AssertionError(s);
                if(entry.get() instanceof ServerRack){
                    for(var variant:entry.get().getStateDefinition().getPossibleStates()){
                        var quads=mc.getBlockRenderer().getBlockModel(variant).getQuads(variant,null,random,ModelData.EMPTY,null);
                        if(quads.isEmpty() || quads.stream().anyMatch(q->q.getSprite()==missing.getParticleIcon()))throw new AssertionError(variant);
                    }
                    System.out.println("NEXUS_CLIENT_PASS 256 rack layouts");
                }
                if(entry.get() instanceof Cable){
                    if(!(model instanceof CableModel))throw new AssertionError("wrapper "+s);
                    for(var m:Cable.Mount.values())for(int mask=0;mask<64;mask++){
                        if(m.side!=null && (mask&(1<<m.side.ordinal()))!=0)continue;
                        for(int mode=0;mode<3;mode++){
                            var layout=new Cable.Layout(m,mask,mode==1?mask:0,mode==2?mask:0);
                            var data=ModelData.of(CableModel.LAYOUT,layout);
                            var quads=model.getQuads(s,null,random,data,null);
                            if(quads.isEmpty())throw new AssertionError(layout);
                            for(var q:quads)if(q.getSprite()==missing.getParticleIcon())throw new AssertionError("texture "+layout);
                            count++;
                        }
                    }
                }
            }
            for(var entry:Nexus.ITEMS.getEntries()){
                var model=mc.getItemRenderer().getModel(entry.get().getDefaultInstance(),null,null,0);
                if(model==missing || model.getQuads(null,null,random,ModelData.EMPTY,null).isEmpty())
                    throw new AssertionError(entry.getId());
                items++;
            }
            System.out.println("NEXUS_CLIENT_PASS "+count+" cable layouts, "+items+" inventory models");
            var registry=net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
            var tab=net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("nexus","nexus"));
            tab.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS,false,registry));
            if(tab.getDisplayItems().size()!=Guide.keys().size()-3)throw new AssertionError("Creative tab size "+tab.getDisplayItems().size());
            screen=new GuideScreen(registry);
            for(var key:Guide.keys()){
                if(Guide.beyondBench(key)||key.equals("encoded_pattern")||java.util.Set.of("demin_water","pg_concentrate","coolant").contains(key))continue;
                var path=java.nio.file.Path.of("../src/main/resources/data/nexus/recipe/"+key+".json");
                var json=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(path));
                var recipe=net.minecraft.world.item.crafting.Recipe.CODEC.parse(registry.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE),json).getOrThrow();
                screen.addRecipe(new net.minecraft.world.item.crafting.RecipeHolder<>(
                   net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("nexus",key),(net.minecraft.world.item.crafting.CraftingRecipe)recipe));
                if(mc.font.split(net.minecraft.network.chat.Component.literal(Guide.description(key)),167).size()>8)throw new AssertionError("Text overflow "+key);
            }
            System.out.println("NEXUS_CLIENT_PASS 128 creative entries, 120 manual crafting recipes and text layout");
        }catch(Throwable ex){System.out.println("NEXUS_CLIENT_FAILED "+ex);ex.printStackTrace();}
        finally{if(screen!=null)mc.setScreen(screen);else mc.stop();}
    }
}
