package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** The first product is requestable. Every declared output must come from the machine. */
final class MachinePattern extends SmeltingRecipe {
    final List<ItemStack> parts,outputs;
    final ItemStack product;
    final ResourceLocation chemical,fluid;
    final int dose,volume;
    final PatternRoute route=new PatternRoute();
    private MachinePattern(List<ItemStack> inputs,List<ItemStack> results,ResourceLocation chemical,int dose,ResourceLocation fluid,int volume){
        super("nexus",CookingBookCategory.MISC,Ingredient.of(inputs.getFirst()),results.getFirst(),0,1);
        parts=List.copyOf(inputs);outputs=List.copyOf(results);product=outputs.getFirst();
        this.chemical=chemical;this.dose=dose;this.fluid=fluid;this.volume=volume;
    }
    static String encode(ItemStack[] inputs,ItemStack result){return encode(inputs,result,null,0);}
    static String encode(ItemStack[] inputs,ItemStack result,ResourceLocation chemical,int dose){
        return encode(inputs,result,chemical,dose,null,0,new ItemStack[0]);
    }
    private static String token(ItemStack stack){
        if(!stack.getComponentsPatch().isEmpty()){
            var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            if(server==null)return "";
            var tag=stack.copyWithCount(1).save(server.registryAccess()).toString();
            if(tag.length()>6000)return "";
            return "%"+Base64.getUrlEncoder().withoutPadding().encodeToString(tag.getBytes(java.nio.charset.StandardCharsets.UTF_8))+"*"+stack.getCount();
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem())+"*"+stack.getCount();
    }
    static String encode(ItemStack[] inputs,ItemStack result,ResourceLocation chemical,int dose,
                         ResourceLocation fluid,int volume,ItemStack[] extra){
        if(result.isEmpty() || token(result).isEmpty())return "";
        StringBuilder id=new StringBuilder("!").append(token(result));
        for(var s:inputs)if(!s.isEmpty()){
            if(token(s).isEmpty())return "";
            id.append("!").append(token(s));
        }
        for(var s:extra)if(!s.isEmpty()){
            if(token(s).isEmpty())return "";
            id.append("!+").append(token(s));
        }
        if(fluid!=null)id.append("!~").append(fluid).append("*").append(volume);
        if(chemical!=null)id.append("!@").append(chemical).append("*").append(dose);
        return decode(id.toString())==null?"":id.toString();
    }
    static MachinePattern decode(String key){
        if(!key.startsWith("!") || key.length()>8192)return null;
        String[] routing=key.substring(1).split("[?]",-1);
        String[] tokens=routing[0].split("!",-1);
        if(tokens.length<2 || tokens.length>14)return null;
        ResourceLocation chem=null,fluid=null;
        int dose=0,volume=0;
        List<ItemStack> items=new ArrayList<>(),results=new ArrayList<>();
        for(int i=0;i<tokens.length;i++){
            String token=tokens[i];
            if(token.isEmpty())return null;
            char type=token.charAt(0);
            boolean marked=type=='+' || type=='~' || type=='@';
            int split=token.lastIndexOf('*'),n=1;
            if((i==0 && marked) || ((i==0 || marked) && split<1))return null;
            if(split>=0){
                try{n=Integer.parseInt(token.substring(split+1));}catch(NumberFormatException e){return null;}
                token=token.substring(0,split);
            }
            if(n<1 || n>Reservoir.LIMIT || token.length()<= (marked?1:0))return null;
            String data=marked?token.substring(1):token;
            if(data.startsWith("%") && (!marked||type=='+')){
                try{
                    var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
                    if(server==null || n>99)return null;
                    var tag=net.minecraft.nbt.TagParser.parseTag(new String(Base64.getUrlDecoder().decode(data.substring(1)),java.nio.charset.StandardCharsets.UTF_8));
                    var stack=ItemStack.parseOptional(server.registryAccess(),tag);
                    if(stack.isEmpty()||n>stack.getMaxStackSize())return null;
                    if(Reservoir.specialized(stack)&&ProcessResource.of(stack)==null)return null;
                    if(i==0||type=='+'){
                        if(results.stream().anyMatch(r->ItemStack.isSameItemSameComponents(r,stack)))return null;
                        results.add(stack.copyWithCount(n));
                    }else items.add(stack.copyWithCount(n));
                    continue;
                }catch(Exception invalid){return null;}
            }
            var id=ResourceLocation.tryParse(data);
            if(id==null)return null;
            if(type=='@'){
                if(chem!=null || !Reservoir.mek() || !Infusion.valid(id))return null;
                chem=id;dose=n;
            }else if(type=='~'){
                if(fluid!=null || !ProcessFluid.valid(id))return null;
                fluid=id;volume=n;
            }else{
                if(!BuiltInRegistries.ITEM.containsKey(id))return null;
                var stack=BuiltInRegistries.ITEM.get(id).getDefaultInstance();
                if(stack.isEmpty() || n>stack.getMaxStackSize())return null;
                if(i==0 || type=='+'){
                    if(results.stream().anyMatch(r->r.is(stack.getItem())))return null;
                    results.add(stack.copyWithCount(n));
                }else items.add(stack.copyWithCount(n));
            }
        }
        if(items.isEmpty() || items.size()>9 || results.size()>3)return null;
        if((chem!=null || fluid!=null) && items.stream().allMatch(s->ProcessResource.of(s)!=null))return null;
        var pattern=new MachinePattern(items,results,chem,dose,fluid,volume);
        return pattern.route.parse(routing)?pattern:null;
    }
    @Override public NonNullList<Ingredient> getIngredients(){
        var inputs=NonNullList.<Ingredient>create();
        for(var s:parts)inputs.add(Ingredient.of(s));
        return inputs;
    }
    private boolean occupied(Grid g,BlockPos pos,Direction fallback){
        var state=g.level.getBlockState(pos);
        for(int i=0;i<outputs.size();i++){
            int code=route.values[9+i];
            var side=PatternRoute.face(code,state,fallback);
            var medium=ProcessResource.of(outputs.get(i));
            if(medium!=null){
                if(medium.gas()){
                    if(Infusion.hasOutput(g,pos,side,medium.key()))return true;
                }else{
                    var fluids=g.level.getCapability(Capabilities.FluidHandler.BLOCK,pos,side);
                    var wanted=new net.neoforged.neoforge.fluids.FluidStack(BuiltInRegistries.FLUID.get(medium.key()),1);
                    if(fluids!=null && !fluids.drain(wanted,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE).isEmpty())return true;
                }
                continue;
            }
            var h=g.level.getCapability(Capabilities.ItemHandler.BLOCK,pos,side);
            if(h==null)continue;
            for(int slot=0;slot<h.getSlots();slot++)
                if((PatternRoute.slot(code)<0||PatternRoute.slot(code)==slot) && ItemStack.isSameItemSameComponents(outputs.get(i),h.getStackInSlot(slot)))return true;
        }
        return false;
    }
    boolean step(Grid g,Device rack,String id){
        for(var d:g.active)if(d.is("provider") && d.recipes.contains(id)){
            for(int offset=0;offset<6;offset++){
                int direction=(offset+d.nextMachine)%6;
                var face=Direction.values()[direction];
                if(d.faceProvider() && d.face!=face)continue;
                var pos=d.getBlockPos().relative(face);var touching=face.getOpposite();
                if(!g.level.hasChunkAt(pos) || g.level.getBlockEntity(pos) instanceof Device machine && (!ThermalProcess.processor(machine.kind)||!machine.owner.equals(d.owner)))continue;
                if(rack.furnace!=null && !rack.furnace.equals(pos))continue;
                if(g.active.stream().anyMatch(other->other!=rack && pos.equals(other.furnace)))continue;
                int index=rack.sent<parts.size()?rack.sent:9+rack.collected;
                if(index>=12)continue;
                int code=route.values[index],target=PatternRoute.slot(code);
                var state=g.level.getBlockState(pos);
                var side=PatternRoute.face(code,state,touching);
                var h=g.level.getCapability(Capabilities.ItemHandler.BLOCK,pos,side);
                if(rack.furnace==null){
                    if(occupied(g,pos,touching))continue;
                    if(d.blocking && h!=null){
                        boolean busy=false;
                        for(int k=0;k<h.getSlots();k++)if(!h.getStackInSlot(k).isEmpty()){busy=true;break;}
                        if(busy)continue;
                    }
                }

                var disks=g.disks();
                if(rack.sent<parts.size()){
                    var sample=parts.get(rack.sent);
                    var resource=ProcessResource.of(sample);
                    if(resource!=null){
                        int moved=resource.transfer(g,pos,side,resource.amount()-rack.partSent,false);
                        if(moved<=0)continue;
                        rack.partSent+=moved;rack.furnace=pos;d.nextMachine=(direction+1)%6;
                        if(rack.partSent==resource.amount()){rack.sent++;rack.partSent=0;}
                        rack.setChanged();return false;
                    }
                    if(h==null)continue;
                    int need=sample.getCount()-rack.partSent;
                    if(need<=0)return false;
                    for(var disk:disks){
                        var entry=disk.find(sample);
                        if(entry==null)continue;
                        var portion=sample.copyWithCount((int)Math.min(need,entry.count));
                        for(int slot=0;slot<h.getSlots();slot++){
                            if(target>=0 && slot!=target)continue;
                            int accepted=portion.getCount()-h.insertItem(slot,portion.copy(),true).getCount();
                            if(accepted<=0 || accepted>portion.getCount())continue;
                            if(fluid!=null && !ProcessFluid.send(g,rack,this,pos,PatternRoute.face(route.values[12],state,touching),true))continue;
                            if(chemical!=null && !Infusion.deliver(g,rack,this,pos,PatternRoute.face(route.values[13],state,touching))){
                                if(rack.furnace!=null)return false;
                                continue;
                            }
                            if(fluid!=null && !ProcessFluid.send(g,rack,this,pos,PatternRoute.face(route.values[12],state,touching),false))return false;
                            int moved=accepted-h.insertItem(slot,portion.copyWithCount(accepted),false).getCount();
                            if(moved<=0)return false;
                            disk.take(entry,moved);g.store.setDirty();rack.partSent+=moved;
                            if(rack.partSent==sample.getCount()){rack.sent++;rack.partSent=0;}
                            rack.furnace=pos;d.nextMachine=(direction+1)%6;rack.setChanged();return false;
                        }
                    }
                    continue;
                }
                if(rack.collected>=outputs.size())return false;
                var out=outputs.get(rack.collected);
                var resource=ProcessResource.of(out);
                if(resource!=null){
                    int moved=resource.transfer(g,pos,side,resource.amount()-rack.partReceived,true);
                    if(moved<=0)return false;
                    rack.partReceived+=moved;rack.setChanged();
                    if(rack.partReceived<resource.amount())return false;
                    rack.partReceived=0;
                    if(++rack.collected<outputs.size())return false;
                    rack.resetDispatch();return true;
                }
                if(h==null)return false;
                int need=out.getCount()-rack.partReceived;
                if(need<=0)return false;
                for(int slot=0;slot<h.getSlots();slot++){
                    if(target>=0 && slot!=target)continue;
                    var sample=h.extractItem(slot,need,true);
                    if(sample.isEmpty() || !ItemStack.isSameItemSameComponents(sample,out) || sample.getCount()>need)continue;
                    if(Grid.add(disks,sample,g.level,true)!=sample.getCount())return false;
                    var taken=h.extractItem(slot,sample.getCount(),false);
                    if(taken.isEmpty())return false;
                    int moved=Grid.add(disks,taken,g.level,false);
                    if(moved<taken.getCount())net.minecraft.world.level.block.Block.popResource(g.level,pos,taken.copyWithCount(taken.getCount()-moved));
                    g.store.setDirty();
                    if(!ItemStack.isSameItemSameComponents(taken,out))return false;
                    rack.partReceived+=moved;rack.setChanged();
                    if(rack.partReceived<out.getCount())return false;
                    rack.partReceived=0;
                    if(++rack.collected<outputs.size())return false;
                    rack.resetDispatch();return true;
                }
                return false;
            }
        }
        return false;
    }
}
