package dev.nexusstorage;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

final class ResourceBus {
    static boolean isBus(Device d){return d!=null && (d.is("importer") || d.is("exporter"));}
    static void set(Device d,int k,int kind,ItemStack sample){
        d.kinds[k]=kind;d.filters[k]=sample.copyWithCount(1);d.setChanged();
    }
    static boolean sample(Device d,ItemStack s,boolean contents){return sample(d,0,s,contents);}
    static boolean sample(Device d,int k,ItemStack stack,boolean contents){
        if(stack.isEmpty() || !contents){set(d,k,0,stack);return true;}
        var s=stack.copyWithCount(1);
        var handler=s.getCapability(Capabilities.FluidHandler.ITEM);
        if(handler!=null)for(int i=0;i<handler.getTanks();i++){
            var f=handler.getFluidInTank(i);
            if(!f.isEmpty())return fluid(d,k,f);
        }
        return Reservoir.mek() && ChemicalBus.sample(d,k,s);
    }
    static boolean fluid(Device d,int k,FluidStack f){
        var icon=Reservoir.ssd(false).getDefaultInstance();
        if(f.isEmpty())return false;
        icon.set(Reservoir.CONTENT.get(),SimpleFluidContent.copyOf(f.copyWithAmount(1)));
        set(d,k,1,icon);return true;
    }
    static boolean ghost(Device d,int k,int kind,String name){
        var id=ResourceLocation.tryParse(name);
        if(id==null)return false;
        if(kind==1 && BuiltInRegistries.FLUID.containsKey(id))return fluid(d,k,new FluidStack(BuiltInRegistries.FLUID.get(id),1));
        if(kind==2 && Reservoir.mek())return ChemicalBus.ghost(d,k,id);
        if(kind!=0 || !BuiltInRegistries.ITEM.containsKey(id))return false;
        var item=BuiltInRegistries.ITEM.get(id).getDefaultInstance();
        if(item.isEmpty())return false;
        set(d,k,0,item);return true;
    }
    static boolean move(Grid g,Device d){return move(g,d,0);}
    static boolean move(Grid g,Device d,int k){
        if(d.filters[k].isEmpty() || d.kinds[k]==0 || d.cards(d.kinds[k]==2?"chemical_card":"fluid_card")==0)return false;
        var pos=d.getBlockPos().relative(d.face);
        if(!g.level.hasChunkAt(pos) || g.level.getBlockEntity(pos) instanceof Device)return false;
        if(d.kinds[k]==2)return Reservoir.mek() && ChemicalBus.move(g,d,k,pos);
        var external=g.level.getCapability(Capabilities.FluidHandler.BLOCK,pos,d.face.getOpposite());
        if(external==null)return false;
        return moveFluid(g,d,k,external);
    }
    static boolean moveFluid(Grid g,Device d,IFluidHandler h){return moveFluid(g,d,0,h);}
    static boolean moveFluid(Grid g,Device d,int k,IFluidHandler external){
        if(d.cards("fluid_card")==0)return false;
        var filter=Reservoir.fluid(d.filters[k]).getFluidInTank(0);
        if(filter.isEmpty())return false;
        for(var port:Reservoir.ports(g,"")){
            if(port.chemical() || port.index()<0 || !port.valid())continue;
            var local=Reservoir.fluid(port.original());
            boolean in=d.is("importer");
            var moved=FluidUtil.tryFluidTransfer(in?local:external,in?external:local,filter.copyWithAmount(d.resourceRate()),true);
            if(!moved.isEmpty()){port.drive().setChanged();return true;}
        }
        return false;
    }
}
