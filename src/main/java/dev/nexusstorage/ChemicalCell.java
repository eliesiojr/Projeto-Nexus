package dev.nexusstorage;

import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import mekanism.common.capabilities.Capabilities;

final class ChemicalCell implements IChemicalHandler {
    private final ItemStack item;
    ChemicalCell(ItemStack item){this.item=item;}
    static void register(RegisterCapabilitiesEvent e){
        e.registerItem(Capabilities.CHEMICAL.item(),(stack,c)->new ChemicalCell(stack),Reservoir.ssd(true));
    }
    public int getChemicalTanks(){return 1;}
    public long getChemicalTankCapacity(int i){return i==0?Reservoir.LIMIT:0;}
    public boolean isValid(int i,ChemicalStack s){
        return i==0 && !s.isEmpty() && !s.getChemical().isRadioactive() && !s.getChemical().hasAttributesWithValidation();
    }
    private net.minecraft.nbt.CompoundTag tag(){return item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
    public ChemicalStack getChemicalInTank(int i){
        var data=tag();
        var key=ResourceLocation.tryParse(data.getString("chemical"));
        if(i!=0 || key==null || !MekanismAPI.CHEMICAL_REGISTRY.containsKey(key))return ChemicalStack.EMPTY;
        return new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.get(key),Math.clamp(data.getLong("amount"),0L,Reservoir.LIMIT));
    }
    public void setChemicalInTank(int i,ChemicalStack value){
        if(i!=0 || !value.isEmpty() && (!isValid(i,value) || value.getAmount()>Reservoir.LIMIT))return;
        CustomData.update(DataComponents.CUSTOM_DATA,item,t->{
            if(value.isEmpty()){t.remove("chemical");t.remove("amount");}
            else{
                t.putString("chemical",MekanismAPI.CHEMICAL_REGISTRY.getKey(value.getChemical()).toString());
                t.putLong("amount",value.getAmount());
            }
        });
    }
    public ChemicalStack insertChemical(int i,ChemicalStack s,Action action){
        if(!isValid(i,s))return s;
        var current=getChemicalInTank(i);
        if(current.isEmpty()?tag().contains("chemical"):!ChemicalStack.isSameChemical(s,current))return s;
        long n=Math.min(s.getAmount(),Reservoir.LIMIT-current.getAmount());
        if(n>0 && action.execute())setChemicalInTank(i,s.copyWithAmount(current.getAmount()+n));
        return n==s.getAmount()?ChemicalStack.EMPTY:s.copyWithAmount(s.getAmount()-n);
    }
    public ChemicalStack extractChemical(int i,long amount,Action action){
        var current=getChemicalInTank(i);
        if(amount<=0 || current.isEmpty())return ChemicalStack.EMPTY;
        long n=Math.min(amount,current.getAmount());
        if(action.execute())setChemicalInTank(i,n==current.getAmount()?ChemicalStack.EMPTY:current.copyWithAmount(current.getAmount()-n));
        return current.copyWithAmount(n);
    }
    static String describe(ItemStack s){
        var tank=new ChemicalCell(s);var c=tank.getChemicalInTank(0);
        return c.isEmpty()?(tank.tag().contains("chemical")?"Químico indisponível":"Químico vazio"):c.getTextComponent().getString()+" "+c.getAmount()+" mB";
    }
    static IChemicalHandler external(Device d){
        var p=d.getBlockPos().relative(d.face);
        if(!d.server().hasChunkAt(p)||d.server().getBlockEntity(p) instanceof Device)return null;
        return d.server().getCapability(Capabilities.CHEMICAL.block(),p,d.face.getOpposite());
    }
    static String snapshot(Device d,ItemStack view){
        var h=external(d);
        if(h!=null)for(int i=0;i<h.getChemicalTanks();i++){
            var c=h.getChemicalInTank(i);
            if(!c.isEmpty()){
                var model=new ChemicalCell(view);
                if(model.isValid(0,c))model.setChemicalInTank(0,c.copyWithAmount(Math.min(c.getAmount(),Reservoir.LIMIT)));
                return c.getTextComponent().getString()+" "+c.getAmount()+" mB";
            }
        }
        return "Vazio";
    }
    static boolean exchangeExternal(Device d,ItemStack held,boolean out){
        var tank=external(d);
        var port=held.getCapability(Capabilities.CHEMICAL.item());
        if(tank==null||port==null)return false;
        var from=out?tank:port;
        var to=out?port:tank;
        var sample=from.extractChemical(Reservoir.LIMIT,Action.SIMULATE);
        if(sample.isEmpty()||sample.getChemical().isRadioactive()||sample.getChemical().hasAttributesWithValidation())return false;
        long n=sample.getAmount()-to.insertChemical(sample.copy(),Action.SIMULATE).getAmount();
        if(n<=0)return false;
        var got=from.extractChemical(sample.copyWithAmount(n),Action.EXECUTE);
        if(got.isEmpty())return false;
        var rest=to.insertChemical(got.copy(),Action.EXECUTE);
        if(!rest.isEmpty())from.insertChemical(rest,Action.EXECUTE);
        return rest.getAmount()<got.getAmount();
    }
    static boolean exchange(ItemStack cell,ItemStack held,boolean out){
        var port=held.getCapability(Capabilities.CHEMICAL.item());
        if(port==null)return false;
        var tank=new ChemicalCell(cell);
        IChemicalHandler from=out?tank:port,to=out?port:tank;
        if(port instanceof ChemicalCell){
            var one=from.extractChemical(0,Reservoir.LIMIT,Action.SIMULATE);
            if(one.isEmpty())return false;
            long amount=one.getAmount()-to.insertChemical(0,one,Action.SIMULATE).getAmount();
            if(amount<=0)return false;
            var removed=from.extractChemical(0,amount,Action.EXECUTE);
            return removed.getAmount()==amount && to.insertChemical(0,removed,Action.EXECUTE).isEmpty();
        }
        var sample=from.extractChemical(Reservoir.LIMIT,Action.SIMULATE);
        if(sample.isEmpty())return false;
        long n=sample.getAmount()-to.insertChemical(sample.copy(),Action.SIMULATE).getAmount();
        if(n<=0)return false;
        var got=from.extractChemical(sample.copyWithAmount(n),Action.EXECUTE);
        return got.getAmount()==n && ChemicalStack.isSameChemical(got,sample) && to.insertChemical(got,Action.EXECUTE).isEmpty();
    }
}
