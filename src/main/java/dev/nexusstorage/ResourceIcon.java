package dev.nexusstorage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

record ResourceIcon(String name,long amount,ResourceLocation texture,int tint){
    static ResourceIcon of(ItemStack stack,boolean chemical){
        if(chemical)return Reservoir.mek()?MekIcon.read(stack):new ResourceIcon("Sem Mekanism",0,null,0);
        var fluid=Reservoir.fluid(stack).getFluidInTank(0);
        if(fluid.isEmpty())return empty();
        var ext=IClientFluidTypeExtensions.of(fluid.getFluid());
        return new ResourceIcon(fluid.getHoverName().getString(),fluid.getAmount(),ext.getStillTexture(fluid),ext.getTintColor(fluid));
    }
    static ResourceIcon empty(){return new ResourceIcon("Vazio",0,null,0);}
    private static class MekIcon {
        static ResourceIcon read(ItemStack stack){
            var c=new ChemicalCell(stack).getChemicalInTank(0);
            if(c.isEmpty())return empty();
            return new ResourceIcon(c.getTextComponent().getString(),c.getAmount(),c.getChemical().getIcon(),c.getChemicalTint()|0xff000000);
        }
    }
    void draw(GuiGraphics g,int x,int y){
        if(texture==null)return;
        var sprite=Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        g.blit(x,y,0,16,16,sprite,((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,(tint>>>24)/255f);
    }
}
