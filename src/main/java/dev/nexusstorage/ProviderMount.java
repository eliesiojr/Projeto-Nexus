package dev.nexusstorage;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.*;

/** Measure the central mounting surface during the chunk rebuild, never on a server tick. */
final class ProviderMount extends BakedModelWrapper<BakedModel>{
    private static final ModelProperty<float[]> DEPTH=new ModelProperty<>();
    private final Map<Direction,BakedModel> mounts;
    ProviderMount(BakedModel base,Map<Direction,BakedModel> mounts){super(base);this.mounts=mounts;}
    static ModelResourceLocation id(Direction d){
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Nexus.ID,"block/provider_mount_"+d.getName()));
    }
    private static float gap(List<BakedQuad> quads,Direction toward){
        int axis=toward.getAxis().ordinal();
        float best=1;
        for(var q:quads){
            if(q.getDirection()!=toward.getOpposite())continue;
            int[] v=q.getVertices();
            float minU=1,minV=1,maxU=0,maxV=0,z=0;
            for(int i=0;i<v.length;i+=v.length/4){
                float u=Float.intBitsToFloat(v[i+(axis+1)%3]),w=Float.intBitsToFloat(v[i+(axis+2)%3]);
                minU=Math.min(u,minU);maxU=Math.max(u,maxU);
                minV=Math.min(w,minV);maxV=Math.max(w,maxV);
                z+=Float.intBitsToFloat(v[i+axis])*.25f;
            }
            if(minU<.69f && maxU>.31f && minV<.69f && maxV>.31f)
                best=Math.min(best,toward.getAxisDirection()==Direction.AxisDirection.POSITIVE?z:1-z);
        }
        return best;
    }
    @Override public ModelData getModelData(BlockAndTintGetter world,BlockPos pos,BlockState s,ModelData data){
        float[] depths=new float[6];Arrays.fill(depths,-1);
        boolean flat=s.getBlock() instanceof ScreenPlate;
        for(var d:Direction.values()){
            if(flat && d!=s.getValue(BlockStateProperties.FACING).getOpposite())continue;
            var p=pos.relative(d);var n=world.getBlockState(p);
            if(n.isAir() || n.getBlock() instanceof Cable || n.getBlock() instanceof ScreenPlate)continue;
            if(!flat && !s.is(Nexus.DEVICES.get("controller").get()) && !(n.getBlock() instanceof DeviceBlock) && !n.hasBlockEntity() && !n.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE))continue;
            if(s.is(Nexus.DEVICES.get("controller").get()) && d==Direction.UP)continue;
            var model=Minecraft.getInstance().getBlockRenderer().getBlockModel(n);
            var rand=RandomSource.create(n.getSeed(p));
            float depth=gap(model.getQuads(n,null,rand,ModelData.EMPTY,null),d);
            if(depth>0)depth=Math.min(depth,gap(model.getQuads(n,d.getOpposite(),rand,ModelData.EMPTY,null),d));
            if(depth>=1){
                var shape=n.getShape(world,p);
                if(shape.isEmpty())continue;
                depth=(float)(d.getAxisDirection()==Direction.AxisDirection.POSITIVE?shape.min(d.getAxis()):1-shape.max(d.getAxis()));
            }
            depths[d.ordinal()]=Math.clamp(depth,0f,.875f);
        }
        return super.getModelData(world,pos,s,data).derive().with(DEPTH,depths).build();
    }
    @Override public List<BakedQuad> getQuads(BlockState s,Direction face,RandomSource r,ModelData data,RenderType layer){
        var original=super.getQuads(s,face,r,data,layer);
        var depths=data.get(DEPTH);
        if(face!=null||depths==null||original.isEmpty())return original;
        var out=new ArrayList<>(original);
        for(var d:Direction.values()){
            float depth=depths[d.ordinal()];
            if(depth<0)continue;
            int axis=d.getAxis().ordinal();
            boolean plus=d.getAxisDirection()==Direction.AxisDirection.POSITIVE;
            for(var q:mounts.get(d).getQuads(null,null,r,ModelData.EMPTY,null)){
                int[] v=q.getVertices().clone();
                for(int i=axis;i<v.length;i+=v.length/4){
                    float a=Float.intBitsToFloat(v[i]);
                    if(plus?a>.999f:a<.001f)v[i]=Float.floatToRawIntBits(plus?1+depth:-depth);
                }
                out.add(new BakedQuad(v,-1,q.getDirection(),q.getSprite(),q.isShade(),q.hasAmbientOcclusion()));
            }
        }
        return out;
    }
}
