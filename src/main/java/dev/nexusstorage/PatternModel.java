package dev.nexusstorage;


import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.resources.model.*;

import net.minecraft.world.item.*;


import net.neoforged.neoforge.client.model.BakedModelWrapper;

// The card faces the player. Shift substitutes the full-size vanilla item model.
final class PatternModel extends BakedModelWrapper<BakedModel>{

    PatternModel(BakedModel base){super(base);}
    private final ItemOverrides overrides=new ItemOverrides(){
        @Override public BakedModel resolve(BakedModel base,ItemStack stack,net.minecraft.client.multiplayer.ClientLevel level,
                net.minecraft.world.entity.LivingEntity holder,int seed){
            var data=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if(data==null || !net.minecraft.client.gui.screens.Screen.hasShiftDown())return originalModel;
            var id=net.minecraft.resources.ResourceLocation.tryParse(data.copyTag().getString("output"));
            if(id==null)return originalModel;
            var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
            if(item==Items.AIR || item==stack.getItem())return originalModel;
            var model=net.minecraft.client.Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(item);
            if(model==null)return originalModel;
            return model;
        }
    };
    @Override public ItemOverrides getOverrides(){return overrides;}
    static void draw(net.minecraft.client.gui.GuiGraphics g,ItemStack stack,int x,int y){
        if(!stack.is(Guide.item("encoded_pattern")) || net.minecraft.client.gui.screens.Screen.hasShiftDown())return;
        var data=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if(data==null)return;
        var id=net.minecraft.resources.ResourceLocation.tryParse(data.copyTag().getString("output"));
        if(id==null)return;
        var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
        if(item==Items.AIR || item==stack.getItem())return;
        // Scissors use screen coordinates even when slots are rendered in a translated pose.
        var matrix=g.pose().last().pose();
        var tl=matrix.transformPosition(new org.joml.Vector3f(x+2,y+1,0));
        var br=matrix.transformPosition(new org.joml.Vector3f(x+14,y+13,0));
        g.enableScissor(Math.round(tl.x),Math.round(tl.y),Math.round(br.x),Math.round(br.y));
        g.pose().pushPose();
        try{
            g.pose().translate(x+3,y+2,70);
            g.pose().scale(.625f,.625f,1f);
            g.renderItem(item.getDefaultInstance(),0,0);
        }finally{g.pose().popPose();g.disableScissor();}
    }
}
