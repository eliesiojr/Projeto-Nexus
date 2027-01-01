package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

/** A pattern represents a plain registry fluid. Never strip components from a custom fluid. */
final class ProcessFluid {
    static boolean valid(ResourceLocation key){
        return key!=null && BuiltInRegistries.FLUID.containsKey(key) &&
            BuiltInRegistries.FLUID.get(key)!=net.minecraft.world.level.material.Fluids.EMPTY;
    }
    static ResourceLocation sample(ItemStack item){
        if(item.isEmpty())return null;
        var h=item.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
        if(h!=null)for(int i=0;i<h.getTanks();i++){
            var s=h.getFluidInTank(i);
            if(!s.isEmpty() && s.getComponentsPatch().isEmpty())return BuiltInRegistries.FLUID.getKey(s.getFluid());
        }
        return null;
    }
    static ItemStack icon(ResourceLocation key,int amount){
        var item=Reservoir.ssd(false).getDefaultInstance();
        Reservoir.fluid(item).fill(new FluidStack(BuiltInRegistries.FLUID.get(key),amount),EXECUTE);
        return item;
    }
    static long available(Grid g,ResourceLocation key){
        var request=new FluidStack(BuiltInRegistries.FLUID.get(key),Reservoir.LIMIT);
        long total=0;
        for(var port:Reservoir.ports(g,""))if(!port.chemical() && port.index()>=0 && port.valid())
            total+=Reservoir.fluid(port.original()).drain(request,SIMULATE).getAmount();
        return total;
    }
    static boolean send(Grid g,Device rack,MachinePattern task,BlockPos pos,Direction side,boolean simulate){
        int left=task.volume-rack.fluidSent;
        if(left==0)return true;
        if(left<0 || !valid(task.fluid) || available(g,task.fluid)<left)return false;
        var target=g.level.getCapability(Capabilities.FluidHandler.BLOCK,pos,side);
        var request=new FluidStack(BuiltInRegistries.FLUID.get(task.fluid),left);
        if(target==null || target.fill(request.copy(),SIMULATE)!=left)return false;
        if(simulate)return true;
        for(var port:Reservoir.ports(g,"")){
            if(port.chemical() || port.index()<0 || !port.valid())continue;
            var cell=Reservoir.fluid(port.original());
            var portion=cell.drain(request.copyWithAmount(left),SIMULATE);
            if(portion.isEmpty())continue;
            int sent=target.fill(portion.copy(),EXECUTE);
            if(sent<=0)return false;
            cell.drain(portion.copyWithAmount(sent),EXECUTE);
            port.drive().setChanged();rack.furnace=pos;rack.fluidSent+=sent;rack.setChanged();
            left-=sent;
            if(left==0)return true;
        }
        return false;
    }
}
