package dev.nexusstorage;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.resources.ResourceLocation;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;

final class ViewerSmoke {
    static int ticks,ready;
    static boolean started;
    static ViewerScreen screen;
    static final ResourceLocation KEY=ResourceLocation.parse("nexus:core_64k");
    static void tick(Minecraft mc){
        if(++ticks>2000)throw new AssertionError("timeout "+mc.screen);
        if(!mc.isGameLoadFinished() || mc.getOverlay()!=null)return;
        if(!started){
            started=true;
            String name="NexusViewerTest-"+System.currentTimeMillis();
            var settings=new LevelSettings(name,GameType.CREATIVE,false,net.minecraft.world.Difficulty.PEACEFUL,true,
                new GameRules(),WorldDataConfiguration.DEFAULT);
            mc.options.renderDistance().set(3);
            mc.createWorldOpenFlows().createFreshLevel(name,settings,new WorldOptions(13L,false,false),
                WorldPresets::createNormalWorldDimensions,mc.screen);
            return;
        }
        if(mc.player==null || mc.level==null || ++ready<100)return;
        if(screen==null){
            screen=new ViewerScreen(new CraftScreen(null),mc.player.getInventory(),null);
            mc.setScreen(screen);return;
        }
        if(ready==130){
            if("jei".equals(System.getenv("NEXUS_VIEWER_TEST")))jei(mc);
            else emi();
            var r=screen.getMenu().pending;
            if(r==null || r.item()!=CraftDemo.K64 || r.layout().get(0)!=CraftDemo.K16 || r.layout().get(2)!=CraftDemo.K16)
                throw new AssertionError("bad transfer");
            System.out.println("VIEWER_PASS "+System.getenv("NEXUS_VIEWER_TEST")+" "+r.source());
        }
        if(ready==145)ModelSmoke.capture(mc,System.getenv("NEXUS_VIEWER_TEST")+"05");
        if(ready==160)mc.stop();
    }
    static void directJei(Minecraft mc,TerminalScreen ui,ResourceLocation key){
        var rt=NexusJei.runtime;
        mezz.jei.api.recipe.RecipeType type=key.getNamespace().equals("mekanism")?
            mezz.jei.api.recipe.RecipeType.createRecipeHolderType(ResourceLocation.parse("mekanism:metallurgic_infusing")):mezz.jei.api.constants.RecipeTypes.CRAFTING;
        var category=rt.getRecipeManager().getRecipeCategory(type);
        var menu=ui.getMenu();
        var handler=(mezz.jei.api.recipe.transfer.IRecipeTransferHandler)rt.getRecipeTransferManager().getRecipeTransferHandler(menu,category).orElseThrow();
        var holder=mc.level.getRecipeManager().byKey(key).orElseThrow();
        var recipe=holder;
        if(handler.transferRecipe(menu,recipe,null,mc.player,false,false)!=null
            || handler.transferRecipe(menu,recipe,null,mc.player,false,true)!=null)throw new AssertionError("live JEI");
    }
    static void directEmi(TerminalScreen ui,ResourceLocation key){
        var handler=NexusEmi.live;
        var recipe=dev.emi.emi.api.EmiApi.getRecipeManager().getRecipe(key);
        var ctx=new EmiCraftContext<>(ui,handler.getInventory(ui),EmiCraftContext.Type.FILL_BUTTON);
        if(recipe==null || !handler.canCraft(recipe,ctx) || !handler.craft(recipe,ctx))throw new AssertionError("live EMI "+recipe);
    }
    static void jei(Minecraft mc){
        var rt=NexusJei.runtime;
        var category=rt.getRecipeManager().getRecipeCategory(mezz.jei.api.constants.RecipeTypes.CRAFTING);
        var menu=screen.getMenu();
        var handler=(mezz.jei.api.recipe.transfer.IRecipeTransferHandler)rt.getRecipeTransferManager().getRecipeTransferHandler(menu,category).orElseThrow();
        var holder=mc.level.getRecipeManager().byKey(KEY).orElseThrow();
        var shaped=new RecipeHolder<CraftingRecipe>(KEY,(CraftingRecipe)holder.value());
        if(handler.transferRecipe(menu,shaped,null,mc.player,false,false)!=null || menu.pending!=null
            || handler.transferRecipe(menu,shaped,null,mc.player,false,true)!=null)throw new AssertionError("JEI");
    }
    static void emi(){
        var handler=NexusEmi.handler;
        var recipe=dev.emi.emi.api.EmiApi.getRecipeManager().getRecipe(KEY);
        var ctx=new EmiCraftContext<>(screen,handler.getInventory(screen),EmiCraftContext.Type.FILL_BUTTON);
        if(recipe==null || !handler.supportsRecipe(recipe) || !handler.canCraft(recipe,ctx)
            || screen.getMenu().pending!=null || !handler.craft(recipe,ctx))throw new AssertionError("EMI "+recipe);
    }
}
