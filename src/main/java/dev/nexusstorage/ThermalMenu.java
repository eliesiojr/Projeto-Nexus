package dev.nexusstorage;

import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;

final class ThermalMenu extends AbstractContainerMenu {
    private final Device host;
    private final Player user;
    private final SimpleContainerData data=new SimpleContainerData(24);
    ThermalMenu(int id, Inventory inv){this(id,inv,null);}
    ThermalMenu(int id, Inventory inv, Device d){
        super(Nexus.THERMAL.get(),id);
        host=d;
        user=inv.player;
        addDataSlots(data);
        for(int row=0;row<4;row++)for(int x=0;x<9;x++)
            addSlot(new Slot(inv,row==3?x:9+row*9+x,14+x*18,155+row*18+(row==3?4:0)));
        sync();
    }
    int get(int i){return data.get(i)&65535;}
    int amount(int i){return get(i)|(get(i+1)<<16);}
    private void put(int i,int n){data.set(i,n&65535);data.set(i+1,n>>>16);}
    private void sync(){
        if(host==null)return;
        var t=host.thermal;
        data.set(0,Pg25Tower.isTower(host.kind)?5:host.is(Pg25Mixer.ID)?4:t.tanks.length==3?3:t.items==null?1:2);
        data.set(1,t.enabled?1:0);
        data.set(2,t.mode);
        put(3,host.power.getEnergyStored());
        put(5,host.power.getMaxEnergyStored());
        for(int i=0;i<t.tanks.length;i++)data.set(7+i,t.tanks[i].getFluidAmount());
        if(t.circuit!=null){
            var s=t.circuit.state();
            put(10,s.hot());put(12,s.warm());put(14,s.cold());
        }
        data.set(16,Pg25Tower.isTower(host.kind)?t.circulated:t.production);
        data.set(17,switch(t.status){
            case "Saída cheia","Saída bloqueada"->1;
            case "Falta fluido"->2;
            case "Faltam ingredientes"->3;
            case "Falta energia"->4;
            case "Sem circuito"->6;
            default->(t.status.startsWith("Torre incompleta")||t.status.startsWith("Misturador incompleto"))?5:0;
        });
        if(t.items!=null)for(int i=0;i<3;i++)data.set(18+i,t.items.getStackInSlot(i).getCount());
        data.set(21,Pg25Tower.isTower(host.kind)?Pg25Tower.layout(host.kind).tank():t.getTankCapacity(0));
        data.set(22,t.progress());
        data.set(23,t.getTankCapacity(0));
    }
    @Override public void broadcastChanges(){sync();super.broadcastChanges();}
    @Override public boolean stillValid(Player p){
        if(host==null)return p.level().isClientSide;
        return p==user && !host.isRemoved() && p.level()==host.getLevel() && !p.isSpectator()
            && host.canOpen(p.getUUID()) && p.distanceToSqr(host.getBlockPos().getCenter())<=64
            && p.level().hasChunkAt(host.getBlockPos()) && p.level().getBlockEntity(host.getBlockPos())==host;
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(host==null||id<0||id>5||!stillValid(p))return false;
        host.thermal.configure(id);
        broadcastChanges();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player p,int i){
        if(!stillValid(p)||i<0||i>=36)return ItemStack.EMPTY;
        var slot=getSlot(i);
        var stack=slot.getItem();
        var old=stack.copy();
        if(!moveItemStackTo(stack,i<27?27:0,i<27?36:27,false))return ItemStack.EMPTY;
        slot.setChanged();
        return old;
    }
}
