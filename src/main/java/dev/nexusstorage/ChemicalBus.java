package dev.nexusstorage;

import mekanism.api.*;
import mekanism.api.chemical.*;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;

final class ChemicalBus {
    static boolean sample(Device d,int k,ItemStack s){
        var h=s.getCapability(Capabilities.CHEMICAL.item());
        if(h!=null)for(int i=0;i<h.getChemicalTanks();i++){
            var c=h.getChemicalInTank(i);
            if(!c.isEmpty())return set(d,k,c);
        }
        return false;
    }
    static boolean ghost(Device d,int k,ResourceLocation key){
        return MekanismAPI.CHEMICAL_REGISTRY.containsKey(key) && set(d,k,new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(key),1));
    }
    static boolean set(Device d,int k,ChemicalStack c){
        var sample=Reservoir.ssd(true).getDefaultInstance();
        var handler=new ChemicalCell(sample);
        if(!handler.isValid(0,c))return false;
        handler.setChemicalInTank(0,c.copyWithAmount(1));ResourceBus.set(d,k,2,sample);return true;
    }
    static boolean move(Grid g,Device d,int k,BlockPos pos){
        var external=g.level.getCapability(Capabilities.CHEMICAL.block(),pos,d.face.getOpposite());
        return external!=null && transfer(g,d,k,external);
    }
    static boolean transfer(Grid g,Device d,IChemicalHandler h){return transfer(g,d,0,h);}
    static boolean transfer(Grid g,Device d,int k,IChemicalHandler external){
        if(d.cards("chemical_card")==0)return false;
        var filter=new ChemicalCell(d.filters[k]).getChemicalInTank(0);
        if(filter.isEmpty())return false;
        boolean in=d.is("importer");
        for(var port:Reservoir.ports(g,"")){
            if(!port.chemical() || port.index()<0 || !port.valid())continue;
            var local=new ChemicalCell(port.original());
            IChemicalHandler source=in?external:local, target=in?local:external;
            var offer=source.extractChemical(filter.copyWithAmount(d.resourceRate()),Action.SIMULATE);
            if(offer.isEmpty() || !ChemicalStack.isSameChemical(filter,offer))continue;
            long amount=offer.getAmount()-target.insertChemical(offer.copy(),Action.SIMULATE).getAmount();
            if(amount<=0)continue;
            var actual=source.extractChemical(offer.copyWithAmount(amount),Action.EXECUTE);
            if(actual.isEmpty())return false;
            var remainder=target.insertChemical(actual,Action.EXECUTE);
            if(!remainder.isEmpty())source.insertChemical(remainder,Action.EXECUTE);
            port.drive().setChanged();return true;
        }
        return false;
    }
    static ResourceLocation key(Object value){
        if(value instanceof ChemicalStack stack)value=stack.getChemical();
        return value instanceof Chemical c?MekanismAPI.CHEMICAL_REGISTRY.getKey(c):null;
    }
}
