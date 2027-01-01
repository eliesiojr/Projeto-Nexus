package dev.nexusstorage;

import java.util.*;
import net.minecraft.world.item.*;
import static net.minecraft.world.item.Items.*;

/** Session-only simulator. No world, inventory or network access. */
final class CraftDemo {
    record Input(Item item,int count){}
    record Recipe(Item item,int yieldCount,boolean furnace,List<Input> inputs,boolean blast,String source,List<Item> layout){
        Recipe(Item item,int count,boolean furnace,List<Input> inputs,boolean blast){this(item,count,furnace,inputs,blast,"",List.of());}
        Recipe(Item item,int yieldCount,boolean furnace,List<Input> inputs){this(item,yieldCount,furnace,inputs,false);}
        String machine(){return blast?"Alto-forno":furnace?"Fornalha":"Bancada";}
    }
    record Step(Recipe recipe,int times,int fuel){}
    record Plan(List<Step> steps,Map<Item,Integer> used,Map<Item,Integer> missing,Set<Recipe> fresh,
                Map<Item,Integer> result,int heat){}
    static final Item SSD=Guide.item("ssd_1k"),CORE=Guide.item("core_1k"),CASE=Guide.item("case"),
            LOGIC=Guide.item("logic"),BLANK=Guide.item("blank_pattern");
    static final Item K4=Guide.item("core_4k"),K16=Guide.item("core_16k"),K64=Guide.item("core_64k"),
        CALC=Guide.item("calculation"),ENG=Guide.item("engineering");
    final List<Item> products=new ArrayList<>(List.of(DIAMOND_SWORD,IRON_PICKAXE,SSD,STICK,IRON_INGOT,CHEST));
    final Map<Item,Integer> stock=new LinkedHashMap<>();
    final Set<Recipe> saved=new LinkedHashSet<>();
    final Map<Item,Recipe> book=new LinkedHashMap<>();
    int product,quantity=1,blanks=6,bag=4,heat=0,completed,ticks;
    boolean birch,paused,cancelled;
    record Past(List<Step> steps,boolean cancelled){}
    final List<Past> history=new ArrayList<>();
    void remember(){
        history.addFirst(new Past(List.copyOf(current.steps()),cancelled));
        if(history.size()>48)history.removeLast();
    }
    Plan current;
    CraftDemo(){
        stock.put(DIAMOND,6);stock.put(OAK_LOG,8);stock.put(BIRCH_LOG,4);stock.put(RAW_IRON,12);
        stock.put(COAL,3);stock.put(QUARTZ,12);stock.put(GOLD_INGOT,6);stock.put(REDSTONE,24);
        stock.put(COPPER_INGOT,8);stock.put(GLASS,6);
        add(OAK_PLANKS,4,OAK_LOG,1);add(BIRCH_PLANKS,4,BIRCH_LOG,1);
        add(IRON_INGOT,1,RAW_IRON,1);
        add(DIAMOND_SWORD,1,DIAMOND,2,STICK,1);
        add(IRON_PICKAXE,1,IRON_INGOT,3,STICK,2);
        add(IRON_SWORD,1,IRON_INGOT,2,STICK,1);
        add(DIAMOND_PICKAXE,1,DIAMOND,3,STICK,2);
        add(GOLDEN_PICKAXE,1,GOLD_INGOT,3,STICK,2);
        add(GOLDEN_SWORD,1,GOLD_INGOT,2,STICK,1);
        add(BLANK,2,GLASS,1,COPPER_INGOT,1,REDSTONE,1,QUARTZ,1);
        add(LOGIC,1,QUARTZ,1,GOLD_INGOT,1,REDSTONE,1);
        add(CORE,1,LOGIC,1,QUARTZ,2,REDSTONE,4);
        add(CASE,1,IRON_INGOT,2,GLASS,1,COPPER_INGOT,1);
        add(SSD,1,CASE,1,CORE,1);
        wood(false);
        add(CALC,1,QUARTZ,1,GLASS,1,REDSTONE,1);
        add(ENG,1,DIAMOND,1,REDSTONE,1,QUARTZ,1);
        add(K4,1,CORE,3,CALC,1);
        add(K16,1,K4,3,CALC,1);
        add(K64,1,K16,3,ENG,1);
        products.add(K64);
        products.add(K16);
    }
    void wood(boolean useBirch){
        if(active())return;
        birch=useBirch;
        Item plank=birch?BIRCH_PLANKS:OAK_PLANKS;
        add(STICK,4,plank,2);add(CHEST,1,plank,8);
    }
    private void add(Item output,int units,Object... pairs){
        List<Input> inputs=new ArrayList<>();
        for(int i=0;i<pairs.length;i+=2)inputs.add(new Input((Item)pairs[i],(Integer)pairs[i+1]));
        book.put(output,new Recipe(output,units,output==IRON_INGOT,List.copyOf(inputs)));
    }
    Item goal(){return products.get(product);}
    boolean active(){return current!=null && !cancelled && completed<current.steps.size();}
    private final class Builder {
        final Map<Item,Integer> work=new LinkedHashMap<>(stock),used=new LinkedHashMap<>(),missing=new LinkedHashMap<>();
        final Set<Recipe> fresh=new LinkedHashSet<>();
        final List<Step> steps=new ArrayList<>();
        int remainingHeat=heat;
        void consume(Item item,int units){
            int available=work.getOrDefault(item,0);
            if(available<units){
                if(book.containsKey(item))build(book.get(item),units-available);
                else{
                    missing.merge(item,units-available,Integer::sum);
                    work.put(item,units);
                }
            }
            work.merge(item,-units,Integer::sum);
        }
        void build(Recipe r,int units){
            int repeats=(units+r.yieldCount-1)/r.yieldCount;
            for(var ingredient:r.inputs)consume(ingredient.item,ingredient.count*repeats);
            int fuel=0;
            if(r.furnace){
                fuel=(Math.max(0,repeats-remainingHeat)+7)/8;
                if(fuel>0)consume(COAL,fuel);
                remainingHeat+=fuel*8-repeats;
            }
            if(!saved.contains(r))fresh.add(r);
            work.merge(r.item,repeats*r.yieldCount,Integer::sum);
            steps.add(new Step(r,repeats,fuel));
        }
    }
    Plan preview(){
        var b=new Builder();
        b.build(book.get(goal()),quantity);
        stock.forEach((item,n)->{
            int consumed=n-b.work.getOrDefault(item,0);
            if(consumed>0)b.used.put(item,consumed);
        });
        if(b.fresh.size()>blanks+bag)b.missing.put(BLANK,b.fresh.size()-blanks-bag);
        return new Plan(b.steps,b.used,b.missing,b.fresh,b.work,b.remainingHeat);
    }
    boolean encode(){
        if(active())return false;
        var p=preview();
        if(!p.missing.isEmpty())return false;
        int count=p.fresh.size(),network=Math.min(blanks,count);
        blanks-=network;bag-=count-network;saved.addAll(p.fresh);
        return true;
    }
    boolean start(){
        if(active())return false;
        Plan p=preview();
        if(!p.missing.isEmpty() || !p.fresh.isEmpty())return false;
        current=p;completed=ticks=0;paused=cancelled=false;
        return true;
    }
    int duration(){return active() && current.steps.get(completed).recipe.furnace?
            (current.steps.get(completed).recipe.blast?33:65):36;}
    void tick(){
        if(!active() || paused || ++ticks<duration())return;
        var step=current.steps.get(completed);
        var r=step.recipe;
        for(var in:r.inputs)stock.merge(in.item,-in.count*step.times,Integer::sum);
        if(r.furnace){
            stock.merge(COAL,-step.fuel,Integer::sum);
            heat+=step.fuel*8-step.times;
        }
        stock.merge(r.item,r.yieldCount*step.times,Integer::sum);
        completed++;ticks=0;if(!active())remember();
    }
    void cancel(){if(active()){cancelled=true;paused=false;remember();}}
    static String name(Item i){
        if(i==DIAMOND_SWORD)return "Espada de diamante";
        if(i==IRON_PICKAXE)return "Picareta de ferro";
        if(i==IRON_SWORD)return "Espada de ferro";
        if(i==DIAMOND_PICKAXE)return "Picareta de diamante";
        if(i==GOLDEN_PICKAXE)return "Picareta de ouro";
        if(i==GOLDEN_SWORD)return "Espada de ouro";
        if(i==BLANK)return "Padrão em branco";
        if(i==STICK)return "Graveto";
        if(i==IRON_INGOT)return "Barra de ferro";
        if(i==CHEST)return "Baú";
        if(i==OAK_PLANKS)return "Tábuas de carvalho";
        if(i==BIRCH_PLANKS)return "Tábuas de bétula";
        if(i==SSD)return "SSD 1K";
        if(i==CASE)return "Carcaça de SSD";
        if(i==LOGIC)return "Processador lógico";
        if(i==K4)return "Núcleo de 4K";
        if(i==K16)return "Núcleo de 16K";
        if(i==K64)return "Núcleo de 64K";
        if(i==CALC)return "Processador de cálculo";
        if(i==ENG)return "Proc. de engenharia";
        if(i==CORE)return "Núcleo de 1K";
        return i.getDescription().getString();
    }
}
