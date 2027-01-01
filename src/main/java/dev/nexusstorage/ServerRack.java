package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.properties.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import dev.nexusstorage.core.Network;

/** Horizontal faces are DATA. Top is LINK. External cooling fits the back, free top or cabinet base. */
final class ServerRack extends Chassis.CabinetPart {
    static final IntegerProperty MASK=IntegerProperty.create("installed",0,31);
    static final List<String> TYPES=List.of("cpu","ram","gpu","nic","psu");
    static final int[] CPU={0,16,64,128,256,1024,2048};
    static final int[] PORT={0,16,32,64,128,256,512};
    static final int[] WATTS={0,8,16,32,64,128,256};
    static final int[] SUPPLY={0,48,96,192,384,768,1536};
    static final int[] MEMORY={0,1,4,16,64,128,256};
    static final String[] NAMES={"CPU","RAM","GPU","NIC","Fonte"};
    ServerRack(String id,Properties props){
        super(id,props);
        registerDefaultState(defaultBlockState().setValue(OPEN,false).setValue(MASK,0));
    }
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.state.BlockState> b){
        super.createBlockStateDefinition(b);b.add(MASK);
    }
    static int index(String id){
        int n=id.length();
        return n>2 && id.charAt(n-2)=='_' && id.charAt(n-1)>='1' && id.charAt(n-1)<='6'
            ?TYPES.indexOf(id.substring(0,n-2)):-1;
    }
    static int tier(Device d,int slot){
        if(d.bays[slot].isEmpty())return 0;
        String id=Guide.key(d.bays[slot].getItem());
        return index(id)==slot?id.charAt(id.length()-1)-'0':0;
    }
    static int capacity(Device d){
        int cpu=CPU[tier(d,0)],ports=PORT[tier(d,3)];
        if(cpu==0 || ports==0 || tier(d,1)==0 || tier(d,4)==0)return 0;
        return Network.local(cpu,Collections.nCopies(4,ports));
    }
    // Fixed per-queue bounds, independent of channel count.
    static int steps(Device d){
        return d.is("server_rack")?256*Math.max(1,tier(d,1)):256;
    }
    static int lanes(Device d){
        if(!d.is("server_rack"))return 1;
        return Math.max(1,Math.min(tier(d,0),tier(d,2)+1));
    }
    static int draw(Device d){
        int watts=4;
        for(int i=0;i<4;i++)watts+=WATTS[tier(d,i)];
        return watts;
    }
    static Device neighbor(Device d,Direction dir){
        var l=d.server();var p=d.getBlockPos().relative(dir);
        return l.hasChunkAt(p) && l.getBlockEntity(p) instanceof Device n && !n.isRemoved() && n.owner.equals(d.owner)?n:null;
    }
    static boolean coolingPart(Device d){
        return switch(d.kind){case "pg_mixer","tower_casing","mixing_tower","cooling_plant","demineralizer","heat_sink","chiller","coolant_pipe","pump","radiator"->true;default->false;};
    }
    // A closed loop has exactly two connections at every point, no unloaded shortcuts.
    static boolean loop(Device base){
        Device prev=null,cur=base;boolean pump=false,radiator=false;
        for(int i=0;i<64;i++){
            int degree=0;Device next=null;
            for(var side:Direction.values()){
                var n=neighbor(cur,side);
                if(n==null || !(n.is("chiller")||n.is("pump")||n.is("radiator")||n.is("coolant_pipe")))continue;
                degree++;
                if(n!=prev)next=n;
            }
            if(degree!=2 || next==null)return false;
            if(next==base)return pump && radiator;
            if(next.is("chiller"))return false;
            pump|=next.is("pump");radiator|=next.is("radiator");
            prev=cur;cur=next;
        }
        return false;
    }
    static int cooling(Device d){
        return d.is("server_rack")?Math.max(local(d),ThermalGrid.read(d,false).supply()):0;
    }
    static int localVolume(Device d){
        var rear=d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
        int best=0,amount=0;
        for(var dir:List.of(rear,Direction.UP,Direction.DOWN)){
            var cooler=neighbor(dir==Direction.DOWN?Cabinet.bottom(d):d,dir);
            if(cooler!=null&&cooler.is("chiller")&&cooler(cooler)>best){
                best=cooler(cooler);amount=cooler.thermal.out().getFluidAmount();
            }
        }
        return amount;
    }
    private static int local(Device d){
        var rear=d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
        int best=cooler(neighbor(Cabinet.bottom(d),Direction.DOWN));
        best=Math.max(best,cooler(neighbor(d,rear)));
        return Math.max(best,cooler(neighbor(d,Direction.UP)));
    }
    private static int cooler(Device base){
        if(base==null || !(base.is("heat_sink") || base.is("chiller")))return 0;
        // One physical cooler cannot serve two facing or vertically stacked racks.
        int mounts=0;
        for(var side:Direction.values()){
            Device n=neighbor(base,side);
            if(n==null)continue;
            if(side==Direction.UP && Cabinet.shelf(n)){
                var head=Cabinet.head(n);
                if(head!=null && head.is("server_rack") && Cabinet.bottom(head)==n)mounts++;
            }else if(n.is("server_rack") && (side.getAxis().isVertical()
                    || n.getBlockState().getValue(HORIZONTAL_FACING)==side))mounts++;
        }
        if(mounts!=1)return 0;
        if(base.is("heat_sink"))return 96;
        return chiller(base);
    }
    static int chiller(Device base){
        int rate=base.thermal.out().getFluidAmount()>=1000?base.thermal.rate():0;
        return loop(base)?rate:rate*384/1200;
    }
    static void service(Device d){
        boolean ready=d.running,trip=d.tripped;int before=d.temperature;
        var reading=ThermalGrid.read(d,true);
        int watts=draw(d),supply=SUPPLY[tier(d,4)],cool=Math.max(local(d),reading.supply());
        int heat=reading.heat();
        int demand=(watts+(cool>96 || reading.supply()>0?32:0))*10;
        boolean powered=Cabinet.formed(d) && cool>0 && capacity(d)>0 && supply>=watts && d.power.getEnergyStored()>=demand;
        if(d.tripped && d.temperature<=55)d.tripped=false;
        if(powered && !d.tripped){
            d.spend(demand);
            d.temperature=Math.clamp(d.temperature+(cool>=heat?-4:Math.min(15,2+(heat-cool)/16)),25,100);
            if(d.temperature>=90)d.tripped=true;
        }else d.temperature=Math.max(25,d.temperature-(cool>0?6:1));
        d.running=powered && !d.tripped && cool>0;
        d.activeUntil=d.running?d.server().getGameTime()+10:-1;
        if(ready!=d.running)Grid.invalidate();
        if(before!=d.temperature || trip!=d.tripped)d.setChanged();
    }
    static int state(Device d){
        if(!Cabinet.formed(d))return 7;
        if(capacity(d)==0)return 1;
        if(draw(d)>SUPPLY[tier(d,4)])return 2;
        if(d.tripped)return 3;
        if(cooling(d)==0)return 4;
        return d.running?6:5;
    }
    static String stateLabel(int state){
        return switch(state){
            case 7->"Complete o gabinete 2×2 ou 2×3";
            case 1->"Hardware incompleto";
            case 2->"Fonte insuficiente";
            case 3->"Proteção térmica";
            case 4->"Sem refrigeração";
            case 5->"Aguardando FE";
            default->"Rack ativo";
        };
    }
    static String status(Device d){
        String text=stateLabel(state(d));
        var r=ThermalGrid.read(d,false);
        return text+" · "+r.heat()+"/"+Math.max(local(d),r.supply())+" calor (+"+r.bonus()+"%) · "+d.temperature+" °C · "+draw(d)+" FE/t · "+capacity(d)+" canais · "+steps(d)+" etapas · "+lanes(d)+" vias";
    }
    static void sync(Device d){
        d.thermalTick=Long.MIN_VALUE;
        int mask=0;
        for(int i=0;i<5;i++)if(tier(d,i)>0)mask|=1<<i;
        d.running=false;d.activeUntil=-1;
        Grid.invalidate();d.setChanged();
        d.server().setBlockAndUpdate(d.getBlockPos(),d.getBlockState().setValue(MASK,mask));
    }
    static void interact(Device d,ServerPlayer p,ItemStack held,double height){
        boolean open=d.getBlockState().getValue(OPEN);
        if(held.isEmpty() && !p.isShiftKeyDown())return;
        if(!open){Device.tell(p,"Abra a porta com a mão vazia");return;}
        int slot=index(Guide.key(held.getItem()));
        if(held.isEmpty()){
            slot=Math.clamp((int)((16-height*16)/3.2),0,4);
            if(d.bays[slot].isEmpty()){Device.tell(p,NAMES[slot]+" · vazio");return;}
            if(!d.recipes.isEmpty()){Device.tell(p,"Pause e cancele ou conclua o pedido antes de remover hardware");return;}
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,d.bays[slot]);
            d.bays[slot]=ItemStack.EMPTY;
        }else{
            if(slot<0){Device.tell(p,"Use CPU, RAM, GPU, NIC ou fonte");return;}
            if(!d.bays[slot].isEmpty()){Device.tell(p,"Shift e mão vazia na bandeja para retirar");return;}
            d.bays[slot]=held.split(1);
        }
        sync(d);Device.tell(p,NAMES[slot]+" · "+status(d));
    }
}
