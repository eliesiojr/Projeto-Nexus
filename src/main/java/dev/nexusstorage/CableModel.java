package dev.nexusstorage;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.*;

@EventBusSubscriber(modid=Nexus.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class CableModel extends BakedModelWrapper<BakedModel> {
    static final ModelProperty<Cable.Layout> LAYOUT=new ModelProperty<>();
    private final Map<String,BakedModel> pieces;
    private final Map<Cable.Part,List<BakedQuad>> cache=new ConcurrentHashMap<>();
    private CableModel(BakedModel base,Map<String,BakedModel> pieces){super(base);this.pieces=pieces;}
    private static Map<String,ModelResourceLocation> ids(String key){
        Map<String,ModelResourceLocation> ids=new HashMap<>();
        var names=new ArrayList<>(List.of("hub","x","y","z"));
        for(var d:Direction.values()){
            String n=d.getName();
            names.addAll(List.of("foot_"+n,"link_"+n,n,n+"_plug",n+"_long",n+"_long_plug"));
        }
        for(var n:names)ids.put(n,ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(
                Nexus.ID,"block/"+key+"_"+n)));
        return ids;
    }
    @SubscribeEvent public static void register(ModelEvent.RegisterAdditional event){
        for(var dir:Direction.values())event.register(ProviderMount.id(dir));
        for(var entry:Nexus.DEVICES.entrySet())if(entry.getValue().get() instanceof Cable)
            ids(entry.getKey()).values().forEach(event::register);
    }
    // Only occupancy is synchronized. Tags 100..107 identify removable drawer faces.
    private static final class BayModel extends BakedModelWrapper<BakedModel>{
        private static final ModelProperty<Integer> BAYS=new ModelProperty<>();
        BayModel(BakedModel base){super(base);}
        @Override public ModelData getModelData(BlockAndTintGetter world,BlockPos pos,BlockState state,ModelData data){
            int mask=world.getBlockEntity(pos) instanceof Device d?d.visibleBays:0;
            return super.getModelData(world,pos,state,data).derive().with(BAYS,mask).build();
        }
        @Override public List<BakedQuad> getQuads(BlockState s,Direction face,RandomSource r,ModelData data,RenderType layer){
            var src=super.getQuads(s,face,r,data,layer);
            if(face!=null||src.isEmpty())return src;
            Integer mask=data.get(BAYS);
            var out=new ArrayList<BakedQuad>(src.size());
            for(var q:src){
                int i=q.getTintIndex()-100;
                if(i<0||i>=8)out.add(q);
                else if(mask!=null&&(mask&(1<<i))!=0)
                    out.add(new BakedQuad(q.getVertices(),-1,q.getDirection(),q.getSprite(),q.isShade(),q.hasAmbientOcclusion()));
            }
            return out;
        }
    }
    @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult event){
        var map=event.getModels();
        var mounts=new EnumMap<Direction,BakedModel>(Direction.class);
        for(var dir:Direction.values())mounts.put(dir,Objects.requireNonNull(map.get(ProviderMount.id(dir))));
        for(String id:List.of("provider","provider_face","controller"))
            for(var s:Nexus.DEVICES.get(id).get().getStateDefinition().getPossibleStates())
                map.computeIfPresent(BlockModelShaper.stateToModelLocation(s),(key,m)->new ProviderMount(m,mounts));
        for(String id:List.of("server_rack","storage_rack","storage_shelf","drive","compute_shelf"))
            for(var state:Nexus.DEVICES.get(id).get().getStateDefinition().getPossibleStates())
                map.computeIfPresent(BlockModelShaper.stateToModelLocation(state),(key,model)->new BayModel(model));
        map.computeIfPresent(new ModelResourceLocation(ResourceLocation.fromNamespaceAndPath(Nexus.ID,"encoded_pattern"),"inventory"),
            (key,model)->new PatternModel(model));
        for(var entry:Nexus.DEVICES.entrySet())if(entry.getValue().get() instanceof Cable cable){
            var pieces=new HashMap<String,BakedModel>();
            ids(entry.getKey()).forEach((n,id)->pieces.put(n,Objects.requireNonNull(map.get(id),id.toString())));
            var model=new CableModel(map.get(BlockModelShaper.stateToModelLocation(cable.defaultBlockState())),pieces);
            for(var s:cable.getStateDefinition().getPossibleStates())map.put(BlockModelShaper.stateToModelLocation(s),model);
        }
    }
    @Override public ModelData getModelData(BlockAndTintGetter world,BlockPos p,BlockState s,ModelData data){
        return data.derive().with(LAYOUT,Cable.layout(world,p,s)).build();
    }
    private List<BakedQuad> translate(Cable.Part part){
        List<BakedQuad> out=new ArrayList<>();
        for(var q:pieces.get(part.model()).getQuads(null,null,RandomSource.create(42),ModelData.EMPTY,null)){
            int[] vertices=q.getVertices().clone();
            for(int i=0;i<vertices.length;i+=vertices.length/4){
                vertices[i]=Float.floatToRawIntBits(Float.intBitsToFloat(vertices[i])+part.x()/16f);
                vertices[i+1]=Float.floatToRawIntBits(Float.intBitsToFloat(vertices[i+1])+part.y()/16f);
                vertices[i+2]=Float.floatToRawIntBits(Float.intBitsToFloat(vertices[i+2])+part.z()/16f);
            }
            out.add(new BakedQuad(vertices,q.getTintIndex(),q.getDirection(),q.getSprite(),q.isShade(),q.hasAmbientOcclusion()));
        }
        return List.copyOf(out);
    }
    @Override public List<BakedQuad> getQuads(BlockState s,Direction face,RandomSource random,ModelData data,RenderType layer){
        if(face!=null)return List.of();
        var layout=data.get(LAYOUT);
        if(layout==null)return super.getQuads(s,null,random,data,layer);
        List<BakedQuad> out=new ArrayList<>();
        for(var part:Cable.parts(layout))out.addAll(cache.computeIfAbsent(part,this::translate));
        return out;
    }
}
