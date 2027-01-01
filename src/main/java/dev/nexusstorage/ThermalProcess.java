package dev.nexusstorage;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.*;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.*;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static dev.nexusstorage.ThermalFluids.*;

/** Inputs are fill-only, output is drain-only. The closed cooling loop has a reversible tank. */
final class ThermalProcess implements IFluidHandler {
    private static final Item[] INGREDIENTS={Items.SUGAR,Items.SLIME_BALL,Items.REDSTONE};
    private final Device d;
    final FluidTank[] tanks;
    final Pg25Controller circuit;
    final ItemStackHandler items;
    private final boolean loop;
    String status="Aguardando";
    static boolean processor(String s){
        return s.equals("demineralizer")||s.equals("pg_mixer")||s.equals("mixing_tower")||s.equals(Pg25Mixer.ID)||Pg25Tower.isTower(s);
    }
    static ThermalProcess create(Device d){
        return processor(d.kind)||d.is("cooling_plant")||d.is("chiller")?new ThermalProcess(d):null;
    }
    private ThermalProcess(Device owner){
        d=owner;
        circuit=(d.is("mixing_tower")||Pg25Tower.isTower(d.kind))?new Pg25Controller(d):null;
        loop=!processor(d.kind);
        tanks=new FluidTank[Pg25Tower.isTower(d.kind)?1:loop?1:(d.is("mixing_tower")||d.is(Pg25Mixer.ID))?3:2];
        for(int i=0;i<tanks.length;i++){
            final int index=i;
            tanks[i]=new FluidTank(d.is("chiller")?1000:16000,f->accepts(index,f.getFluid())){
                @Override protected void onContentsChanged(){d.setChanged();}
            };
        }
        items=!d.is("pg_mixer")?null:new ItemStackHandler(3){
            @Override public boolean isItemValid(int slot,ItemStack stack){return stack.is(INGREDIENTS[slot]);}
            @Override protected void onContentsChanged(int slot){d.setChanged();}
        };
    }
    private boolean accepts(int i,Fluid f){
        if(Pg25Tower.isTower(d.kind))return f==MIX.source.get();
        if(loop)return f==MIX.source.get()||f==PURE.source.get();
        if(d.is("demineralizer"))return f==(i==0?Fluids.WATER:PURE.source.get());
        if(d.is("pg_mixer"))return f==(i==0?PURE.source.get():PG.source.get());
        return f==(i==0?PURE.source.get():i==1?PG.source.get():MIX.source.get());
    }
    public int getTanks(){return tanks.length;}
    public FluidStack getFluidInTank(int i){return tanks[i].getFluid();}
    public int getTankCapacity(int i){return tanks[i].getCapacity();}
    public boolean isFluidValid(int i,FluidStack f){return (loop||i<tanks.length-1)&&tanks[i].isFluidValid(f);}
    public int fill(FluidStack f,FluidAction action){
        for(int i=0;i<tanks.length;i++)if(isFluidValid(i,f))return tanks[i].fill(f,action);
        return 0;
    }
    FluidTank out(){return tanks[tanks.length-1];}
    public FluidStack drain(int amount,FluidAction action){return out().drain(amount,action);}
    public FluidStack drain(FluidStack f,FluidAction action){return out().drain(f,action);}
    int rate(){
        Fluid f=out().getFluid().getFluid();
        return f==PURE.source.get()?720:f==MIX.source.get()?1200:0;
    }
    int height(){
        var back=d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
        var center=d.getBlockPos().relative(back);
        for(int y=0;y<6;y++){
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
                var p=center.offset(x,y,z);
                if(p.equals(d.getBlockPos()))continue;
                if(!d.server().hasChunkAt(p))return y;
                if(x==0 && z==0){
                    if(!d.server().isEmptyBlock(p))return y;
                }else if(!(d.server().getBlockEntity(p) instanceof Device n)
                    ||!n.is("tower_casing")||!n.owner.equals(d.owner))return y;
            }
        }
        return 6;
    }
    private int lastHeight=-1;
    void join(int height){
        if(height==lastHeight && (height<2||d.server().getGameTime()%100!=0))return;
        var l=d.server();var center=d.getBlockPos().relative(d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite());
        for(int y=0;y<Math.max(height,lastHeight<0?6:lastHeight);y++)for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var p=center.offset(x,y,z);
            if(!l.hasChunkAt(p)||!(l.getBlockEntity(p) instanceof Device wall)||!wall.is("tower_casing")||!wall.owner.equals(d.owner))continue;
            var s=wall.getBlockState();
            int role=height<2||y>=height?0:y==0?1:y==height-1?3:2;
            if(s.getValue(Chassis.TowerWall.COURSE)!=role)l.setBlock(p,s.setValue(Chassis.TowerWall.COURSE,role),2);
        }
        lastHeight=height;
    }
    boolean enabled=true;
    int mode, production,circulated;
    private int quarters;
    int progress(){return quarters;}
    void configure(int button){
        if(button==0){enabled=!enabled;production=0;circulated=0;status="Aguardando ciclo";}
        else if(button>=1 && button<=5){mode=button-1;quarters=0;}
        d.setChanged();
    }
    void tick(){
        production=0;
        if(Pg25Tower.isTower(d.kind)){Pg25Tower.tick(d,this);return;}
        boolean pg25=d.is(Pg25Mixer.ID);
        if(pg25){
            boolean formed=Pg25Mixer.formed(d);
            Pg25Mixer.visuals(d,formed);
            if(!formed){status="Misturador incompleto";return;}
        }
        int height=d.is("mixing_tower")?height():pg25?8:2;
        if(d.is("mixing_tower"))join(height);
        if(height<2){status="Torre incompleta · 3×3 oca, mínimo 2 andares";return;}
        if(!enabled){status="Desligada";return;}
        int budget=(height-1)*(mode==0?4:mode)+quarters;
        if(quarters!=budget%4){
            quarters=budget%4;
            d.setChanged();
        }
        int made=0;
        status="Aguardando ciclo";
        for(int i=0;i<budget/4;i++){
            boolean mixing=items!=null,tower=d.is("mixing_tower")||pg25;
            int water=mixing?250:tower?750:1000;
            int volume=mixing?250:1000;
            int cost=mixing?1000:tower?4000:2000;
            if(out().getSpace()<volume){status="Saída cheia";break;}
            if(tanks[0].getFluidAmount()<water || tower&&tanks[1].getFluidAmount()<250){status="Falta fluido";break;}
            if(mixing && (items.getStackInSlot(0).getCount()<4||items.getStackInSlot(1).isEmpty()
                    ||items.getStackInSlot(2).isEmpty())){status="Faltam ingredientes";break;}
            if(d.power.getEnergyStored()<cost){status="Falta energia";break;}
            var product=new FluidStack((mixing?PG:tower?MIX:PURE).source.get(),volume);
            if(out().fill(product,FluidAction.SIMULATE)!=volume){status="Saída bloqueada";break;}
            d.spend(cost);
            tanks[0].drain(water,EXECUTE);
            if(tower)tanks[1].drain(250,EXECUTE);
            if(mixing)for(int k=0;k<3;k++)items.extractItem(k,k==0?4:1,false);
            out().fill(product,EXECUTE);made+=volume;
        }
        production=made;
        if(made>0)status="Produção "+made+" mB/s";
    }
    void use(ServerPlayer p,ItemStack held){
        if(!d.module.isEmpty()&&held.isEmpty()&&p.isShiftKeyDown()){
            p.setItemInHand(InteractionHand.MAIN_HAND,d.module);d.module=ItemStack.EMPTY;d.setChanged();return;
        }
        if(!held.isEmpty()&&FluidUtil.interactWithFluidHandler(p,InteractionHand.MAIN_HAND,this))return;
        if(processor(d.kind)&&held.isEmpty()&&!p.isShiftKeyDown()){
            p.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,user)->new ThermalMenu(id,inv,d),
                d.getBlockState().getBlock().getName()));
            return;
        }
        if(items!=null){
            for(int i=0;i<3;i++){
                if(items.isItemValid(i,held)){
                    var rest=items.insertItem(i,held.copy(),false);
                    held.setCount(rest.getCount());break;
                }
                if(held.isEmpty()&&p.isShiftKeyDown()&&!items.getStackInSlot(i).isEmpty()){
                    p.setItemInHand(InteractionHand.MAIN_HAND,items.extractItem(i,64,false));return;
                }
            }
        }
        int mb=out().getFluidAmount();
        if(d.is("cooling_plant")){
            var r=ThermalGrid.read(d,false);
            Device.tell(p,r.state()+" · "+mb+" mB · "+r.racks()+" racks · "+r.total()+"/"+r.capacity());return;
        }
        if(d.is("chiller")){Device.tell(p,"Chiller · "+mb+" mB · "+ServerRack.chiller(d));return;}
        String inputs=tanks[0].getFluidAmount()+(tanks.length==3?" + "+tanks[1].getFluidAmount():"");
        if(items!=null)inputs+=" · "+items.getStackInSlot(0).getCount()+"/4 "+items.getStackInSlot(1).getCount()+"/1 "+items.getStackInSlot(2).getCount()+"/1";
        Device.tell(p,status+" · "+inputs+" → "+mb+" mB · "+d.power.getEnergyStored()+" FE");
    }
    void save(CompoundTag tag,HolderLookup.Provider reg){
        tag.putInt("thermalQuarters",quarters);
        tag.putBoolean("thermalOff",!enabled);tag.putInt("thermalMode",mode);
        if(circuit!=null)circuit.save(tag);
        for(int i=0;i<tanks.length;i++)tag.put("tank"+i,tanks[i].writeToNBT(reg,new CompoundTag()));
        if(items!=null)tag.put("reagents",items.serializeNBT(reg));
    }
    void load(CompoundTag tag,HolderLookup.Provider reg){
        quarters=Math.clamp(tag.getInt("thermalQuarters"),0,3);
        enabled=!tag.getBoolean("thermalOff");mode=Math.clamp(tag.getInt("thermalMode"),0,4);
        if(circuit!=null)circuit.load(tag);
        for(int i=0;i<tanks.length;i++)if(tag.contains("tank"+i))tanks[i].readFromNBT(reg,tag.getCompound("tank"+i));
        if(items!=null&&tag.contains("reagents"))items.deserializeNBT(reg,tag.getCompound("reagents"));
    }
}
