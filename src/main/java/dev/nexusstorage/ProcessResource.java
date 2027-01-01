package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

/** A filled ghost SSD describes a volume. No physical SSD is sent to the machine. */
record ProcessResource(boolean gas,ResourceLocation key,int amount){
    static ProcessResource of(ItemStack stack){
        if(stack.is(Reservoir.ssd(false))){
            var f=Reservoir.fluid(stack).getFluidInTank(0);
            if(!f.isEmpty() && f.getComponentsPatch().isEmpty())
                return new ProcessResource(false,BuiltInRegistries.FLUID.getKey(f.getFluid()),f.getAmount());
        }
        if(Reservoir.mek() && stack.is(Reservoir.ssd(true)))return Infusion.resource(stack);
        return null;
    }
    long available(Grid grid){return gas?Infusion.available(grid,key):ProcessFluid.available(grid,key);}
    int transfer(Grid g,BlockPos pos,Direction side,int left,boolean output){
        if(left<=0 || left>amount)return 0;
        if(gas)return Infusion.transfer(g,pos,side,this,left,output);
        var machine=g.level.getCapability(Capabilities.FluidHandler.BLOCK,pos,side);
        if(machine==null)return 0;
        var f=new FluidStack(BuiltInRegistries.FLUID.get(key),left);
        for(var port:Reservoir.ports(g,"")){
            if(port.chemical() || port.index()<0 || !port.valid())continue;
            var local=Reservoir.fluid(port.original());
            IFluidHandler from=output?machine:local,to=output?local:machine;
            var offer=from.drain(f.copy(),SIMULATE);
            if(offer.isEmpty()||!FluidStack.isSameFluidSameComponents(f,offer)||offer.getAmount()>left)continue;
            int fit=to.fill(offer.copy(),SIMULATE);
            if(fit<=0||fit>offer.getAmount())continue;
            int sent;
            if(output){
                var actual=machine.drain(f.copyWithAmount(fit),EXECUTE);
                if(actual.isEmpty())return 0;
                sent=local.fill(actual.copy(),EXECUTE);
                if(sent<actual.getAmount())machine.fill(actual.copyWithAmount(actual.getAmount()-sent),EXECUTE);
                if(!FluidStack.isSameFluidSameComponents(actual,f))sent=0;
            }else{
                sent=machine.fill(offer.copyWithAmount(fit),EXECUTE);
                if(sent>0)local.drain(f.copyWithAmount(sent),EXECUTE);
            }
            port.drive().setChanged();return sent;
        }
        return 0;
    }
}
