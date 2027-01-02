package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import dev.nexusstorage.core.Network;

/** The controller owns inventory and queues independently of the physical sockets. */
final class ServerRack extends Chassis.CabinetPart {
    static final IntegerProperty HARDWARE=IntegerProperty.create("hardware",0,3);
    static final IntegerProperty REAR_MASK=IntegerProperty.create("rear_installed",0,7);
    static final List<String> TYPES=List.of("cpu","ram","gpu","nic","psu");
    static final int[] CPU={0,16,64,128,256,1024,2048};
    static final int[] PORT={0,16,32,64,128,256,512};
    static final int[] WATTS={0,8,16,32,64,128,256};
    static final int[] SUPPLY={0,48,96,192,384,768,1536};
    static final int[] MEMORY={0,1,4,16,64,128,256};
    static final String[] NAMES={"CPU","RAM","GPU","NIC","Fonte 1","Fonte 2"};
    static final int REAR_START=3;
    ServerRack(String id,Properties props){
        super(id,props);
        registerDefaultState(defaultBlockState().setValue(OPEN,false).setValue(HARDWARE,0).setValue(REAR_MASK,0).setValue(Cabinet.NET_PORT,0));
    }
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.state.BlockState> b){
        super.createBlockStateDefinition(b);b.add(HARDWARE,REAR_MASK,Cabinet.NET_PORT);
    }
    static int index(String id){
        int n=id.length();
        return n>2 && id.charAt(n-2)=='_' && id.charAt(n-1)>='1' && id.charAt(n-1)<='6'
            ?TYPES.indexOf(id.substring(0,n-2)):-1;
    }
    static ItemStack component(Device d,int slot){
        if(slot>=REAR_START)return d.rear[slot-REAR_START];
        return hardware(d)==slot+1?d.module:ItemStack.EMPTY;
    }
    static int componentType(int slot){
        return Math.min(slot,TYPES.size()-1);
    }
    static int tier(Device d,int slot){
        var stack=component(d,slot);
        if(stack.isEmpty())return 0;
        String id=Guide.key(stack.getItem());
        return index(id)==componentType(slot)?id.charAt(id.length()-1)-'0':0;
    }
    static int hardware(Device d){
        if(d.module.isEmpty())return 0;
        int type=index(Guide.key(d.module.getItem()));
        return type>=0&&type<3?type+1:0;
    }
    static List<Device> shelves(Device d){
        if(!d.is("server_rack")||d.getLevel()==null||!Cabinet.formed(d))return List.of();
        var parts=new ArrayList<Device>(5);
        Cabinet.attach(d,parts);
        return parts;
    }
    private static int resource(Device d,int type,int[] values){
        int sum=values==null?tier(d,type):values[tier(d,type)];
        for(var part:shelves(d)){
            int t=tier(part,type);
            sum+=values==null?t:values[t];
        }
        return sum;
    }
    static int supply(Device d){return SUPPLY[tier(d,4)]+SUPPLY[tier(d,5)];}
    static int capacity(Device d){
        int cpu=resource(d,0,CPU),ports=PORT[tier(d,3)];
        if(cpu==0 || ports==0 || resource(d,1,null)==0 || supply(d)==0)return 0;
        return Network.local(Math.min(CPU[6],cpu),Collections.nCopies(4,ports));
    }
    // Fixed per-queue bounds, independent of channel count.
    static int steps(Device d){
        return d.is("server_rack")?256*Math.max(1,resource(d,1,null)):256;
    }
    static int lanes(Device d){
        if(!d.is("server_rack"))return 1;
        return Math.max(1,Math.min(resource(d,0,null),resource(d,2,null)+1));
    }
    static int draw(Device d){
        int watts=4;
        for(int i=0;i<3;i++)watts+=resource(d,i,WATTS);
        watts+=WATTS[tier(d,3)];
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
        for(var port:Cabinet.thermalPorts(d)){
            var cooler=neighbor(port,rear);
            if(cooler!=null&&cooler.is("chiller")&&cooler(cooler)>best){
                best=cooler(cooler);amount=cooler.thermal.out().getFluidAmount();
            }
        }
        return amount;
    }
    private static int local(Device d){
        var rear=d.getBlockState().getValue(HORIZONTAL_FACING).getOpposite();
        int best=0;
        for(var port:Cabinet.thermalPorts(d))best=Math.max(best,cooler(neighbor(port,rear)));
        return best;
    }
    private static int cooler(Device base){
        if(base==null || !(base.is("heat_sink") || base.is("chiller")))return 0;
        // One physical cooler cannot serve two facing or vertically stacked racks.
        int mounts=0;
        for(var side:Direction.values()){
            Device n=neighbor(base,side);
            if(n!=null && Cabinet.thermalHead(n,side.getOpposite())!=null)mounts++;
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
        int watts=draw(d),supply=supply(d),cool=Math.max(local(d),reading.supply());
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
        if(draw(d)>supply(d))return 2;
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
    static BlockState hardwareState(Device d,BlockState state){
        int rearMask=0;
        for(int i=0;i<d.rear.length;i++)if(tier(d,i+REAR_START)>0)rearMask|=1<<i;
        return state.setValue(HARDWARE,hardware(d)).setValue(REAR_MASK,rearMask);
    }
    static void sync(Device d){
        d.thermalTick=Long.MIN_VALUE;
        d.running=false;d.activeUntil=-1;
        Grid.invalidate();d.setChanged();
        Cabinet.refresh(d.server(),d.getBlockPos());
    }
    static boolean hardwareBusy(Device root){
        if(!root.recipes.isEmpty())return true;
        var parts=new ArrayList<Device>(5);
        Cabinet.attach(root,parts);
        return parts.stream().anyMatch(part->!part.recipes.isEmpty());
    }
    static boolean canInstallShelf(Device d){
        var root=Cabinet.head(d);
        return d.modularFront()&&root!=null&&root.is("server_rack")&&Cabinet.formed(root)
            &&d.module.isEmpty()&&!d.hasBays();
    }
    static void interactShelf(Device d,ServerPlayer p,ItemStack held){
        var root=Cabinet.head(d);
        if(!held.isEmpty()&&(root==null||!root.is("server_rack")||!Cabinet.formed(root))){
            Device.tell(p,"Complete o gabinete antes de instalar hardware");return;
        }
        if(held.isEmpty()&&(!d.recipes.isEmpty()||root!=null&&root.is("server_rack")&&hardwareBusy(root))){
            Device.tell(p,"Conclua ou cancele os pedidos antes de alterar hardware");return;
        }
        if(held.isEmpty()){
            if(!p.isShiftKeyDown()||hardware(d)==0)return;
            p.setItemInHand(InteractionHand.MAIN_HAND,d.module);
            d.module=ItemStack.EMPTY;
        }else{
            int type=index(Guide.key(held.getItem()));
            if(type<0||type>2){Device.tell(p,"Use CPU, RAM ou GPU");return;}
            if(!canInstallShelf(d)){Device.tell(p,"Retire os SSDs ou o componente da bandeja");return;}
            d.module=held.split(1);
        }
        if(d!=root){
            d.setChanged();
            d.server().setBlockAndUpdate(d.getBlockPos(),d.getBlockState().setValue(HARDWARE,hardware(d)));
            Grid.invalidate();
        }
        if(root!=null&&root.is("server_rack")){sync(root);Device.tell(p,status(root));}
    }
    static void interactRear(Device d,ServerPlayer p,ItemStack held,int slot){
        String name=NAMES[slot+REAR_START];
        if(held.isEmpty()){
            if(d.rear[slot].isEmpty()){Device.tell(p,name+" · vazio");return;}
            if(hardwareBusy(d)){
                Device.tell(p,"Conclua ou cancele os pedidos antes de retirar hardware");return;
            }
            p.setItemInHand(InteractionHand.MAIN_HAND,d.rear[slot]);
            d.rear[slot]=ItemStack.EMPTY;
        }else{
            int type=index(Guide.key(held.getItem()));
            if(type!=componentType(slot+REAR_START)){Device.tell(p,"Encaixe traseiro: "+name);return;}
            if(!d.rear[slot].isEmpty()){Device.tell(p,"Shift e mão vazia no encaixe para retirar");return;}
            d.rear[slot]=held.split(1);
        }
        sync(d);Device.tell(p,name+" · "+status(d));
    }
}
