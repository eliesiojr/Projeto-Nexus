package dev.nexusstorage;

import java.util.*;
import mekanism.api.*;
import mekanism.api.chemical.*;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

final class Infusion {
    static ProcessResource resource(ItemStack s){
        var c=new ChemicalCell(s).getChemicalInTank(0);
        var key=ChemicalBus.key(c);
        return c.isEmpty()||!valid(key)?null:new ProcessResource(true,key,(int)c.getAmount());
    }
    static boolean hasOutput(Grid g,BlockPos pos,Direction side,ResourceLocation id){
        var h=g.level.getCapability(Capabilities.CHEMICAL.block(),pos,side);
        return h!=null && !h.extractChemical(new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(id),1),Action.SIMULATE).isEmpty();
    }
    static int transfer(Grid g,BlockPos pos,Direction side,ProcessResource r,int left,boolean output){
        var machine=g.level.getCapability(Capabilities.CHEMICAL.block(),pos,side);
        if(machine==null||!valid(r.key()))return 0;
        var request=new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(r.key()),left);
        for(var p:Reservoir.ports(g,"")){
            if(!p.chemical()||p.index()<0||!p.valid())continue;
            var local=new ChemicalCell(p.original());
            IChemicalHandler from=output?machine:local,to=output?local:machine;
            var offer=from.extractChemical(request.copy(),Action.SIMULATE);
            if(offer.isEmpty()||!ChemicalStack.isSameChemical(offer,request)||offer.getAmount()>left)continue;
            long fit=offer.getAmount()-to.insertChemical(offer.copy(),Action.SIMULATE).getAmount();
            if(fit<=0)continue;
            long sent;
            if(output){
                var actual=machine.extractChemical(request.copyWithAmount(fit),Action.EXECUTE);
                if(actual.isEmpty())return 0;
                var rest=local.insertChemical(actual.copy(),Action.EXECUTE);
                sent=actual.getAmount()-rest.getAmount();
                if(!rest.isEmpty())machine.insertChemical(rest,Action.EXECUTE);
                if(!ChemicalStack.isSameChemical(actual,request))sent=0;
            }else{
                sent=fit-machine.insertChemical(request.copyWithAmount(fit),Action.EXECUTE).getAmount();
                if(sent>0)local.extractChemical(0,sent,Action.EXECUTE);
            }
            p.drive().setChanged();return (int)sent;
        }
        return 0;
    }
    static boolean supports(Recipe<?> r){
        return r instanceof ItemStackChemicalToItemStackRecipe inf && !inf.perTickUsage()
            && inf.getChemicalInput().amount()>0 && inf.getChemicalInput().amount()<=Reservoir.LIMIT;
    }
    static String pattern(Grid g,Recipe<?> r){
        if(!supports(r))return "";
        var inf=(ItemStackChemicalToItemStackRecipe)r;
        var choices=inf.getItemInput().getRepresentations();
        var chemicals=inf.getChemicalInput().getRepresentations();
        if(choices.isEmpty() || chemicals.isEmpty())return "";
        var c=chemicals.getFirst();
        var id=ChemicalBus.key(c);
        if(id==null || !valid(id))return "";
        var item=choices.getFirst();
        if(item.isEmpty() || !item.getComponentsPatch().isEmpty())return "";
        return MachinePattern.encode(new ItemStack[]{item.copyWithCount((int)inf.getItemInput().getNeededAmount(item))},
            inf.getOutput(item.copy(),c.copy()),id,(int)inf.getChemicalInput().amount());
    }
    static boolean valid(ResourceLocation key){
        if(key==null || !MekanismAPI.CHEMICAL_REGISTRY.containsKey(key))return false;
        var c=MekanismAPI.CHEMICAL_REGISTRY.get(key);
        return c!=MekanismAPI.EMPTY_CHEMICAL && !c.isRadioactive() && !c.hasAttributesWithValidation();
    }
    static ResourceLocation sample(ItemStack s){
        if(s.isEmpty())return null;
        var h=s.getCapability(Capabilities.CHEMICAL.item());
        if(h==null)return null;
        for(int i=0;i<h.getChemicalTanks();i++){
            var value=h.getChemicalInTank(i);
            if(!value.isEmpty())return ChemicalBus.key(value);
        }
        return null;
    }
    static ItemStack icon(ResourceLocation key,int amount){
        if(!valid(key))return ItemStack.EMPTY;
        var icon=Reservoir.ssd(true).getDefaultInstance();
        new ChemicalCell(icon).setChemicalInTank(0,new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(key),amount));
        return icon;
    }
    static long available(Grid g,ResourceLocation key){
        long total=0;
        for(var p:Reservoir.ports(g,""))if(p.chemical() && p.index()>=0){
            var s=new ChemicalCell(p.original()).getChemicalInTank(0);
            if(!s.isEmpty() && key.equals(ChemicalBus.key(s)))total+=s.getAmount();
        }
        return total;
    }
    static boolean deliver(Grid g,Device rack,MachinePattern task,BlockPos pos,Direction side){
        if(!valid(task.chemical))return false;
        int remaining=task.dose-rack.delivered;
        if(remaining==0)return true;
        if(remaining<0 || available(g,task.chemical)<remaining)return false;
        var requested=new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(task.chemical),remaining);
        var target=g.level.getCapability(Capabilities.CHEMICAL.block(),pos,side);
        if(target==null || !target.insertChemical(requested.copy(),Action.SIMULATE).isEmpty())return false;
        for(var port:Reservoir.ports(g,"")){
            if(port.index()<0 || !port.chemical() || !port.valid())continue;
            var cell=new ChemicalCell(port.original());
            var stack=cell.getChemicalInTank(0);
            if(!ChemicalStack.isSameChemical(stack,requested))continue;
            long n=Math.min(remaining,stack.getAmount());
            long sent=n-target.insertChemical(requested.copyWithAmount(n),Action.EXECUTE).getAmount();
            if(sent<=0)return false;
            cell.extractChemical(0,sent,Action.EXECUTE);port.drive().setChanged();
            rack.delivered+=(int)sent;rack.furnace=pos;rack.setChanged();
            remaining-=sent;
            if(remaining==0)return true;
        }
        return false;
    }
}
