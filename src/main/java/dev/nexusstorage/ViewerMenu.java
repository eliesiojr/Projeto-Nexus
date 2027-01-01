package dev.nexusstorage;

import java.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

/** Preview slots are inert. Only a server-created menu can authorize installation. */
public final class ViewerMenu extends AbstractContainerMenu {
    final Inventory inventory;
    CraftDemo.Recipe pending;
    final List<List<Item>> options=new ArrayList<>();
    final Device host;
    ViewerMenu(int id,Inventory inventory){this(id,inventory,null);}
    ViewerMenu(int id,Inventory inventory,Device host){

        super(Nexus.VIEWER.get(),id);
        this.inventory=inventory;this.host=host;
        // EMI recognizes container screens by their slots. These only mark the ghost grid.
        var grid=new net.minecraft.world.SimpleContainer(9);
        for(int i=0;i<9;i++)addSlot(new net.minecraft.world.inventory.Slot(grid,i,10+i%3*21,43+i/3*21){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player player){return false;}
            @Override public boolean isActive(){return false;}
        });
    }
    @Override public boolean stillValid(Player p){
        if(host==null)return p.level().isClientSide;
        return p==inventory.player && !host.isRemoved() && !p.isSpectator() && p.getUUID().equals(host.owner)
            && p.level()==host.getLevel() && p.distanceToSqr(host.getBlockPos().getCenter())<=64;
    }
    String save(net.minecraft.server.level.ServerPlayer user,net.minecraft.resources.ResourceLocation id){
        if(host==null || !stillValid(user))return "Acesso negado";
        var level=user.serverLevel();
        if(!level.hasChunkAt(host.getBlockPos()) || level.getBlockEntity(host.getBlockPos())!=host)return "Terminal indisponível";
        var holder=level.getRecipeManager().byKey(id).orElse(null);
        if(!accept(holder,false))return "Receita incompatível";
        var net=Grid.scan(host);
        if(!net.online(host))return net.reason(host);
        return Manufacturing.teach(net,user,id.toString());
    }
    @Override public boolean clickMenuButton(Player player,int button){
        if(button!=0 || host==null || !(player instanceof net.minecraft.server.level.ServerPlayer server)
            || !stillValid(player) || !Grid.scan(host).online(host))return false;
        host.openPatterns(server);return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}

    boolean accept(RecipeHolder<?> holder,boolean commit){
        if(holder==null)return false;
        var r=holder.value();
        if(containerId!=0 && r instanceof BlastingRecipe)return false;
        if(!(r instanceof ShapedRecipe || r instanceof ShapelessRecipe ||
             r instanceof SmeltingRecipe || r instanceof BlastingRecipe) || r.isSpecial())return false;
        var result=r.getResultItem(inventory.player.level().registryAccess());
        if(result.isEmpty() || !result.getComponentsPatch().isEmpty())return false;
        var parts=r.getIngredients();
        if(parts.isEmpty() || parts.size()>9 || !r.canCraftInDimensions(3,3))return false;
        int width=r instanceof ShapedRecipe shaped?shaped.getWidth():3;
        if(width<=0 || width>3)return false;
        List<List<Item>> choices=new ArrayList<>(Collections.nCopies(9,List.of(Items.AIR)));
        for(int i=0;i<parts.size();i++){
            Ingredient ingredient=parts.get(i);
            if(ingredient.isEmpty())continue;
            if(!ingredient.isSimple())return false;
            var items=Arrays.stream(ingredient.getItems()).filter(s->!s.isEmpty() && s.getComponentsPatch().isEmpty())
                .map(ItemStack::getItem).distinct().toList();
            int slot=i/width*3+i%width;
            if(items.isEmpty() || slot>=9)return false;
            choices.set(slot,items);
        }
        var grid=choices.stream().map(List::getFirst).toList();
        if(grid.stream().allMatch(i->i==Items.AIR))return false;
        if(commit){
            options.clear();options.addAll(choices);
            pending=new CraftDemo.Recipe(result.getItem(),result.getCount(),r instanceof AbstractCookingRecipe,
                inputs(grid),r instanceof BlastingRecipe,holder.id().toString(),grid);
        }
        return true;
    }
    private static List<CraftDemo.Input> inputs(List<Item> grid){
        Map<Item,Integer> counts=new LinkedHashMap<>();
        for(Item i:grid)if(i!=Items.AIR)counts.merge(i,1,Integer::sum);
        return counts.entrySet().stream().map(e->new CraftDemo.Input(e.getKey(),e.getValue())).toList();
    }
    void cycle(int slot){
        if(options.isEmpty() || pending==null)return;
        var possible=options.get(slot);
        if(possible.size()<2)return;
        var grid=new ArrayList<>(pending.layout());
        grid.set(slot,possible.get((possible.indexOf(grid.get(slot))+1)%possible.size()));
        pending=new CraftDemo.Recipe(pending.item(),pending.yieldCount(),pending.furnace(),inputs(grid),
            pending.blast(),pending.source(),List.copyOf(grid));
    }
}
