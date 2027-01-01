package dev.nexusstorage;

import java.util.Optional;
import mezz.jei.api.*;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.*;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.*;

@JeiPlugin
public final class NexusJei implements IModPlugin {
    static String search(){return runtime==null?"":runtime.getIngredientFilter().getFilterText();}
    static void search(String text){if(runtime!=null)runtime.getIngredientFilter().setFilterText(text);}
    static mezz.jei.api.runtime.IJeiRuntime runtime;
    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime value){runtime=value;}
    @Override public void onRuntimeUnavailable(){runtime=null;}
    @Override public ResourceLocation getPluginUid(){return ResourceLocation.fromNamespaceAndPath("nexus","patterns");}
    @Override public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration registry){
        registry.addGhostIngredientHandler(TerminalScreen.class,new mezz.jei.api.gui.handlers.IGhostIngredientHandler<TerminalScreen>(){
            public <I> java.util.List<Target<I>> getTargetsTyped(TerminalScreen screen,mezz.jei.api.ingredients.ITypedIngredient<I> ingredient,boolean start){
                var targets=new java.util.ArrayList<Target<I>>();
                if(screen.getMenu().val(TerminalMenu.TAB)==TerminalMenu.BUS){
                    for(int k=0;k<screen.getMenu().val(TerminalMenu.HEIGHT)*screen.getMenu().val(13);k++){
                        int cell=k,index=screen.busIndex(k);
                        targets.add(new Target<I>(){
                            public net.minecraft.client.renderer.Rect2i getArea(){
                                return new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft()+screen.busX(cell),screen.getGuiTop()+screen.busY(cell),18,18);
                            }
                            public void accept(I item){screen.busGhost(index,item);}
                        });
                    }
                    return targets;
                }
                if(screen.machineTarget() && ingredient.getIngredient() instanceof net.neoforged.neoforge.fluids.FluidStack){
                    targets.add(new Target<I>(){
                        public net.minecraft.client.renderer.Rect2i getArea(){
                            return new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft()+184,screen.getGuiTop()+172,20,20);
                        }
                        public void accept(I item){screen.ghostFluid(item);}
                    });
                    return targets;
                }
                if(screen.chemicalTarget() && ChemicalBus.key(ingredient.getIngredient())!=null){
                    targets.add(new Target<I>(){
                        public net.minecraft.client.renderer.Rect2i getArea(){
                            return new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft()+208,screen.getGuiTop()+172,20,20);
                        }
                        public void accept(I item){screen.ghostChemical(item);}
                    });
                    return targets;
                }
                if(screen.getMenu().val(TerminalMenu.TAB)!=TerminalMenu.PATTERNS || ingredient.getItemStack().isEmpty())return targets;
                if(screen.machineTarget())for(int k=0;k<3;k++){
                    int index=k;
                    targets.add(new Target<I>(){
                        public net.minecraft.client.renderer.Rect2i getArea(){
                            return new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft()+272,screen.getGuiTop()+TerminalScreen.outputY(index),20,20);
                        }
                        public void accept(I item){screen.ghostOutput(index,ingredient.getItemStack().orElseThrow());}
                    });
                }
                for(int i=0;i<9;i++){
                    int slot=i;
                    targets.add(new Target<I>(){
                        public net.minecraft.client.renderer.Rect2i getArea(){
                            return new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft()+184+20*(slot%3),screen.getGuiTop()+67+20*(slot/3),20,20);
                        }
                        public void accept(I item){screen.ghostIngredient(slot,ingredient.getItemStack().orElseThrow());}
                    });
                }
                return targets;
            }
            public void onComplete(){}
        });
    }
    @Override public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration){
        add(registration,RecipeTypes.CRAFTING);
        add(registration,RecipeTypes.SMELTING);
        add(registration,RecipeTypes.BLASTING);
        add(registration,RecipeTypes.SMOKING);
        add(registration,RecipeTypes.STONECUTTING);
        add(registration,RecipeTypes.SMITHING);
        if(Reservoir.mek())add(registration,RecipeType.createRecipeHolderType(ResourceLocation.parse("mekanism:metallurgic_infusing")));
    }
    private <R extends Recipe<?>> void add(IRecipeTransferRegistration registry,RecipeType<RecipeHolder<R>> type){
        registry.addRecipeTransferHandler(new IRecipeTransferHandler<TerminalMenu,RecipeHolder<R>>(){
            public Class<TerminalMenu> getContainerClass(){return TerminalMenu.class;}
            public Optional<MenuType<TerminalMenu>> getMenuType(){return Optional.of(Nexus.TERMINAL.get());}
            public RecipeType<RecipeHolder<R>> getRecipeType(){return type;}
            public IRecipeTransferError transferRecipe(TerminalMenu menu,RecipeHolder<R> holder,IRecipeSlotsView slots,
                                                      Player player,boolean max,boolean transfer){
                return player.containerMenu==menu && TerminalScreen.transfer(menu,holder,transfer)
                    ?null:registry.getTransferHelper().createInternalError();
            }
        },type);
        registry.addRecipeTransferHandler(new IRecipeTransferHandler<ViewerMenu,RecipeHolder<R>>(){
            public Class<ViewerMenu> getContainerClass(){return ViewerMenu.class;}
            public Optional<MenuType<ViewerMenu>> getMenuType(){return Optional.of(Nexus.VIEWER.get());}
            public RecipeType<RecipeHolder<R>> getRecipeType(){return type;}
            public IRecipeTransferError transferRecipe(ViewerMenu menu,RecipeHolder<R> holder,IRecipeSlotsView slots,
                                                      Player player,boolean max,boolean transfer){
                return menu.accept(holder,transfer)?null:registry.getTransferHelper().createInternalError();
            }
        },type);
    }
}
