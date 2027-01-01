package dev.nexusstorage;

import java.util.*;
import net.minecraft.world.item.Item;
import static net.minecraft.world.item.Items.*;

/** Ghost slots in the training screen. The output is derived, never picked by the player. */
final class PatternDraft {
    final CraftDemo demo;
    final Item[] grid=new Item[9];
    final CraftDemo.Recipe initial;
    final List<Item> palette=List.of(DIAMOND,IRON_INGOT,GOLD_INGOT,STICK,OAK_LOG,BIRCH_LOG,OAK_PLANKS,BIRCH_PLANKS,
            RAW_IRON,GLASS,COPPER_INGOT,QUARTZ,REDSTONE,CraftDemo.LOGIC,CraftDemo.CASE,CraftDemo.CORE,
            CraftDemo.K4,CraftDemo.K16,CraftDemo.CALC,CraftDemo.ENG);
    Item held;
    int machine;
    PatternDraft(CraftDemo demo,CraftDemo.Recipe recipe){
        this.demo=demo;initial=recipe;restore();
    }
    void restore(){load(initial);}
    private void load(CraftDemo.Recipe r){
        held=null;machine=r.blast()?2:r.furnace()?1:0;
        System.arraycopy(layout(r),0,grid,0,9);
    }
    List<CraftDemo.Recipe> alternatives(){
        Set<CraftDemo.Recipe> all=new LinkedHashSet<>();
        all.add(initial);
        for(var r:demo.saved)if(r.source().isEmpty() && r.item()==initial.item())all.add(r);
        Item output=initial.item();
        if(output==STICK || output==CHEST){
            for(Item plank:List.of(OAK_PLANKS,BIRCH_PLANKS))
                all.add(new CraftDemo.Recipe(output,initial.yieldCount(),false,
                    List.of(new CraftDemo.Input(plank,output==STICK?2:8))));
        }else if(initial.furnace()){
            all.add(new CraftDemo.Recipe(output,1,true,initial.inputs(),!initial.blast()));
        }
        return List.copyOf(all);
    }
    void next(){
        var variants=alternatives();
        load(variants.get((variants.indexOf(match())+1)%variants.size()));
    }
    boolean canReplace(){
        var next=match();
        return !demo.active() && next!=null && next.item()==initial.item() &&
            demo.saved.contains(initial) && !demo.saved.contains(next);
    }
    boolean replace(){
        if(!canReplace())return false;
        var slots=new ArrayList<>(demo.saved);
        slots.set(slots.indexOf(initial),match());
        demo.saved.clear();demo.saved.addAll(slots);
        return apply(false);
    }
    private static boolean shaped(Item i){
        return i==DIAMOND_SWORD || i==IRON_SWORD || i==GOLDEN_SWORD ||
               i==IRON_PICKAXE || i==DIAMOND_PICKAXE || i==GOLDEN_PICKAXE || i==STICK || i==CHEST;
    }
    private static Item[] layout(CraftDemo.Recipe recipe){
        if(!recipe.layout().isEmpty())return recipe.layout().stream().map(i->i==AIR?null:i).toArray(Item[]::new);
        var product=recipe.item();
        int[] slots=product==CHEST?new int[]{0,1,2,3,5,6,7,8}:
            product==STICK?new int[]{1,4}:
            product==IRON_SWORD || product==DIAMOND_SWORD || product==GOLDEN_SWORD?new int[]{1,4,7}:
            shaped(product)?new int[]{0,1,2,4,7}:new int[]{0,1,2,3,4,5,6,7,8};
        Item[] result=new Item[9];
        int j=0;
        for(var i:recipe.inputs())for(int n=0;n<i.count();n++)result[slots[j++]]=i.item();
        return result;
    }
    private static Map<Item,Integer> counts(Item[] a){
        Map<Item,Integer> m=new LinkedHashMap<>();
        for(var i:a)if(i!=null)m.merge(i,1,Integer::sum);
        return m;
    }
    private static Item[] aligned(Item[] a){
        int row=2,col=2;
        for(int i=0;i<9;i++)if(a[i]!=null){row=Math.min(row,i/3);col=Math.min(col,i%3);}
        Item[] b=new Item[9];
        for(int i=0;i<9;i++)if(a[i]!=null)b[i-row*3-col]=a[i];
        return b;
    }
    CraftDemo.Recipe match(){
        var m=counts(grid);
        if(machine!=0){
            if(grid[0]!=RAW_IRON || m.size()!=1 || m.get(RAW_IRON)!=1)return null;
            return new CraftDemo.Recipe(IRON_INGOT,1,true,demo.book.get(IRON_INGOT).inputs(),machine==2);
        }
        if(m.size()>0 && m.keySet().stream().allMatch(i->i==OAK_PLANKS || i==BIRCH_PLANKS)){
            int n=Arrays.stream(grid).mapToInt(i->i==null?0:1).sum();
            var a=aligned(grid);
            if((n==2 && a[0]!=null && a[3]!=null) || (n==8 && a[4]==null)){
                var parts=new ArrayList<CraftDemo.Input>();
                for(var k:List.of(OAK_PLANKS,BIRCH_PLANKS))if(m.containsKey(k))parts.add(new CraftDemo.Input(k,m.get(k)));
                return new CraftDemo.Recipe(n==2?STICK:CHEST,n==2?4:1,false,List.copyOf(parts));
            }
        }
        for(var r:demo.book.values()){
            if(r.furnace() || r.item()==STICK || r.item()==CHEST)continue;
            var a=layout(r);
            if(shaped(r.item())?Arrays.equals(aligned(grid),aligned(a)):m.equals(counts(a)))return r;
        }
        return null;
    }
    boolean apply(boolean encode){
        var r=match();
        if(r==null || demo.active())return false;
        if(encode && !demo.saved.contains(r)){
            if(demo.blanks>0)demo.blanks--;
            else if(demo.bag>0)demo.bag--;
            else return false;
            demo.saved.add(r);
        }
        demo.book.put(r.item(),r);
        if(!demo.products.contains(r.item()))demo.products.add(r.item());
        if(r.item()==STICK || r.item()==CHEST)demo.birch=r.inputs().getFirst().item()==BIRCH_PLANKS;
        return true;
    }
}
