package dev.nexusstorage;

import dev.emi.emi.api.*;
import dev.emi.emi.api.recipe.*;
import dev.emi.emi.api.recipe.handler.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.Minecraft;

@EmiEntrypoint
public final class NexusEmi implements EmiPlugin {
    static String search(){return EmiApi.getSearchText();}
    static void search(String text){EmiApi.setSearchText(text);}
    static EmiRecipeHandler<TerminalMenu> live;
    static EmiRecipeHandler<ViewerMenu> handler;
    @Override public void register(EmiRegistry registry){
        registry.addDragDropHandler(TerminalScreen.class,(screen,ingredient,x,y)->{
            if(screen.getMenu().val(TerminalMenu.TAB)==TerminalMenu.BUS && !ingredient.getEmiStacks().isEmpty()){
                int target=screen.busAt(x,y);if(target<0)return false;
                var stack=ingredient.getEmiStacks().getFirst();
                return screen.busGhost(target,stack.getItemStack().isEmpty()?stack.getKey():stack.getItemStack());
            }
            if(screen.machineTarget() && !ingredient.getEmiStacks().isEmpty()){
                var entry=ingredient.getEmiStacks().getFirst();
                int dx=x-screen.getGuiLeft(),dy=y-screen.getGuiTop();
                if(dx>=184 && dx<204 && dy>=172 && dy<192)return screen.ghostFluid(entry.getKey());
                if(dx>=272 && dx<292)for(int k=0;k<3;k++){
                    int top=TerminalScreen.outputY(k);
                    if(dy>=top && dy<top+20)return screen.ghostOutput(k,entry.getItemStack());
                }
            }
            if(screen.chemicalTarget() && !ingredient.getEmiStacks().isEmpty()
                && x>=screen.getGuiLeft()+208 && x<screen.getGuiLeft()+228 && y>=screen.getGuiTop()+172 && y<screen.getGuiTop()+192)
                return screen.ghostChemical(ingredient.getEmiStacks().getFirst().getKey());
            int slot=screen.ghostAt(x,y);
            if(slot<0 || ingredient.getEmiStacks().isEmpty())return false;
            return screen.ghostIngredient(slot,ingredient.getEmiStacks().getFirst().getItemStack());
        });
        live=new EmiRecipeHandler<TerminalMenu>(){
            public EmiPlayerInventory getInventory(AbstractContainerScreen<TerminalMenu> screen){
                return new EmiPlayerInventory(Minecraft.getInstance().player);
            }
            public boolean supportsRecipe(EmiRecipe recipe){return recipe.getBackingRecipe()!=null;}
            public boolean canCraft(EmiRecipe r,EmiCraftContext<TerminalMenu> c){
                return TerminalScreen.transfer(c.getScreenHandler(),r.getBackingRecipe(),false);
            }
            public boolean craft(EmiRecipe r,EmiCraftContext<TerminalMenu> c){
                return TerminalScreen.transfer(c.getScreenHandler(),r.getBackingRecipe(),true);
            }
        };
        registry.addRecipeHandler(Nexus.TERMINAL.get(),live);
        handler=new EmiRecipeHandler<ViewerMenu>(){
            public EmiPlayerInventory getInventory(AbstractContainerScreen<ViewerMenu> screen){
                return new EmiPlayerInventory(Minecraft.getInstance().player);
            }
            public boolean supportsRecipe(EmiRecipe recipe){return recipe.getBackingRecipe()!=null;}
            public boolean canCraft(EmiRecipe recipe,EmiCraftContext<ViewerMenu> context){
                return context.getScreenHandler().accept(recipe.getBackingRecipe(),false);
            }
            public boolean craft(EmiRecipe recipe,EmiCraftContext<ViewerMenu> context){
                return context.getScreenHandler().accept(recipe.getBackingRecipe(),true);
            }
        };
        registry.addRecipeHandler(Nexus.VIEWER.get(),handler);
    }
}
