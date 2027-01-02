package dev.nexusstorage;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

final class Reservoir {
    static final int LIMIT=64000;
    static final DeferredRegister<DataComponentType<?>> TYPES=DeferredRegister.create(Registries.DATA_COMPONENT_TYPE,Nexus.ID);
    static final java.util.function.Supplier<DataComponentType<SimpleFluidContent>> CONTENT=TYPES.register("fluid",
        ()->DataComponentType.<SimpleFluidContent>builder().persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC).build());
    static boolean mek(){return net.neoforged.fml.ModList.get().isLoaded("mekanism");}
    static Item cell(){return Nexus.ITEMS_REF.get("reservoir").get();}
    static Item ssd(boolean chemical){return Nexus.ITEMS_REF.get(chemical?"chemical_ssd":"fluid_ssd").get();}
    static boolean specialized(ItemStack s){return s.is(ssd(false)) || s.is(ssd(true));}
    static boolean installed(Device d){return d.module.is(cell());}
    static boolean install(Device d,int i,ItemStack s){
        if(!d.drive() || !specialized(s) || !d.bays[i].isEmpty())return false;
        d.bays[i]=s.split(1);d.setChanged();return true;
    }
    static net.neoforged.neoforge.fluids.capability.IFluidHandler external(Device d){
        var p=d.getBlockPos().relative(d.face);
        if(!d.server().hasChunkAt(p)||d.server().getBlockEntity(p) instanceof Device)return null;
        return d.server().getCapability(Capabilities.FluidHandler.BLOCK,p,d.face.getOpposite());
    }
    record Port(Device drive,int index,boolean chemical,ItemStack original){
        boolean valid(){
            if(drive.isRemoved())return false;
            if(index==-2)return drive.upgrades[chemical?5:4]==original && !original.isEmpty()
                && (chemical?mek()&&ChemicalCell.external(drive)!=null:external(drive)!=null);
            return (index<0?drive.module:drive.bays[index])==original && original.is(index<0?cell():ssd(chemical));}
        String name(){return (index==-2?"Externo":index<0?"Legado":"Baia "+(index+1))+" · "+drive.getBlockPos().toShortString();}
        String contents(){
            if(index==-2)return snapshot().getHoverName().getString();
            if(chemical)return mek()?ChemicalCell.describe(original):"Mekanism ausente";
            var f=fluid(original).getFluidInTank(0);
            return f.isEmpty()?"Vazio":f.getHoverName().getString()+" "+f.getAmount()+" mB";
        }
        private ItemStack snapshot(){
            var view=ssd(chemical).getDefaultInstance();
            String label="Vazio";
            if(chemical)label=ChemicalCell.snapshot(drive,view);
            else{
                var h=external(drive);
                if(h!=null)for(int i=0;i<h.getTanks();i++){
                    var f=h.getFluidInTank(i);
                    if(!f.isEmpty()){
                        view.set(CONTENT.get(),SimpleFluidContent.copyOf(f.copy()));
                        label=f.getHoverName().getString()+" "+f.getAmount()+" mB";break;
                    }
                }
            }
            view.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(name()+" · "+label));
            return view;
        }
        ItemStack display(){
            if(index==-2)return snapshot();
            var s=original.copy();
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(name()));
            return s;
        }
    }
    static java.util.List<Port> ports(Grid g,String query){
        var list=new java.util.ArrayList<Port>();
        for(var d:g.active)if(d.drive()){
            for(int i=0;i<8;i++)if(specialized(d.bays[i]))list.add(new Port(d,i,d.bays[i].is(ssd(true)),d.bays[i]));
            if(installed(d)){
                list.add(new Port(d,-1,false,d.module));
                if(mek())list.add(new Port(d,-1,true,d.module));
            }
        }
        for(var d:g.active)if(d.is("external")){
            if(d.cards("fluid_card")>0 && external(d)!=null)list.add(new Port(d,-2,false,d.upgrades[4]));
            if(d.cards("chemical_card")>0 && mek() && ChemicalCell.external(d)!=null)list.add(new Port(d,-2,true,d.upgrades[5]));
        }
        if(!query.isBlank())list.removeIf(p->!(p.name()+" "+p.contents()+" "+(p.chemical?"químicos":"fluidos")).toLowerCase(java.util.Locale.ROOT).contains(query));
        return list;
    }
    static FluidHandlerItemStack fluid(ItemStack s){return new FluidHandlerItemStack(CONTENT,s,LIMIT);}
    static void register(RegisterCapabilitiesEvent e){
        e.registerItem(Capabilities.FluidHandler.ITEM,(s,c)->fluid(s),ssd(false));
        if(mek())ChemicalCell.register(e);
    }
    static ItemStack exchange(Port p,ItemStack cursor,boolean withdraw){
        if(!p.valid() || cursor.getCount()!=1 || (p.index==-1 && !withdraw) || cursor.is(cell()))return ItemStack.EMPTY;
        var d=p.drive;
        if(p.index==-2){
            var copy=cursor.copy();
            if(p.chemical)return ChemicalCell.exchangeExternal(d,copy,withdraw)?copy:ItemStack.EMPTY;
            var dest=copy.getCapability(Capabilities.FluidHandler.ITEM);
            var source=external(d);
            if(dest==null||source==null)return ItemStack.EMPTY;
            var moved=withdraw?FluidUtil.tryFluidTransfer(dest,source,LIMIT,true):FluidUtil.tryFluidTransfer(source,dest,LIMIT,true);
            return moved.isEmpty()?ItemStack.EMPTY:dest.getContainer();
        }
        var work=p.original.copy();
        var held=cursor.copy();
        if(p.chemical){
            if(!mek() || !ChemicalCell.exchange(work,held,withdraw))return ItemStack.EMPTY;
        }else{
            var port=held.getCapability(Capabilities.FluidHandler.ITEM);
            var tank=fluid(work);
            if(port==null || (withdraw?FluidUtil.tryFluidTransfer(port,tank,LIMIT,true):FluidUtil.tryFluidTransfer(tank,port,LIMIT,true)).isEmpty())return ItemStack.EMPTY;
            held=port.getContainer();
        }
        if(held.isEmpty() || !p.valid())return ItemStack.EMPTY;
        if(p.index<0)d.module=work;else d.bays[p.index]=work;
        d.setChanged();return held;
    }
}
