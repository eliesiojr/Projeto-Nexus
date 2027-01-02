package dev.nexusstorage;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

final class Manufacturing {
    static Recipe<?> recipe(Grid g,String id){
        if(id.startsWith("!"))return MachinePattern.decode(id);
        var key=ResourceLocation.tryParse(id);
        if(key==null)return null;
        var holder=g.level.getRecipeManager().byKey(key).orElse(null);
        if(holder==null || holder.value().isSpecial())return null;
        Recipe<?> r=holder.value();
        return supported(r)?r:null;
    }
    static boolean supported(Recipe<?> r){
        return r instanceof CraftingRecipe || r instanceof SmeltingRecipe || r instanceof BlastingRecipe ||
            r instanceof SmokingRecipe || r instanceof StonecutterRecipe || r instanceof SmithingTransformRecipe;
    }
    private static final Map<Recipe<?>,List<Ingredient>> smithing=Collections.synchronizedMap(new WeakHashMap<>());
    static List<Ingredient> inputs(Recipe<?> r){
        if(!(r instanceof SmithingTransformRecipe s))return r.getIngredients();
        return smithing.computeIfAbsent(r,key->List.of(choices(s::isTemplateIngredient),choices(s::isBaseIngredient),choices(s::isAdditionIngredient)));
    }
    private static Ingredient choices(java.util.function.Predicate<ItemStack> predicate){
        return Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
            .map(net.minecraft.world.item.Item::getDefaultInstance).filter(predicate));
    }
    static List<String> matches(Grid g,ItemStack sample){
        return java.util.stream.Stream.concat(g.level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream(),
                g.level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING).stream())
            .filter(h->!h.value().isSpecial() && ItemStack.isSameItemSameComponents(sample,
                    h.value().getResultItem(g.level.registryAccess())))
            .map(h->h.id().toString()).sorted().toList();
    }
    static String teach(Grid g,ServerPlayer user,String id){return teach(g,user,id,null);}
    static String teach(Grid g,ServerPlayer user,String id,Device target){return teach(g,user,id,target,null);}
    static String teach(Grid g,ServerPlayer user,String id,Device target,Device terminal){
        if(recipe(g,id)==null)return "Receita indisponível";
        Device free=null;
        for(var d:g.active)if(d.is("provider")){
            if(d.recipes.contains(id))return "Padrão já cadastrado";
            if((target==null || target==d) && free==null && d.recipes.size()<d.patternLimit())free=d;
        }
        if(free==null)return "Instale um provedor com vaga";
        if(!consumeBlank(g,user,terminal))return "Falta um padrão em branco";
        free.recipes.add(id);free.setChanged();return id.startsWith("!")?"Padrão gravado":"Gravado "+id;
    }
    static boolean consumeBlank(Grid g,ServerPlayer user,Device terminal){
        if(terminal!=null && terminal.module.is(Guide.item("blank_pattern"))){
            terminal.module.shrink(1);terminal.setChanged();return true;
        }
        var blank=Nexus.ITEMS_REF.get("blank_pattern").get();
        for(var disk:g.disks()){
            var entry=disk.find(blank.getDefaultInstance());
            if(entry!=null){
                disk.take(entry,1);g.store.setDirty();
                return true;
            }
        }
        for(var stack:user.getInventory().items)if(stack.is(blank)){
            stack.shrink(1);user.getInventory().setChanged();
            return true;
        }
        return false;
    }
    static String order(Grid g,String id,int count){return order(g,id,count,false);}
    static String order(Grid g,String id,int count,boolean notifyDone){
        if(count<1 || count>64)return "Quantidade inválida";
        if(recipe(g,id)==null)return "Receita ausente";
        var d=g.active.stream().filter(node->node.readyForCraft() && node.recipes.isEmpty() && g.online(node))
            .max(Comparator.comparingInt(ServerRack::steps).thenComparingInt(ServerRack::lanes)).orElse(null);
        if(d!=null){
            var order=new Planner(g,ServerRack.steps(d));
            if(!order.reservePending())return "Há uma receita indisponível na fila";
            for(int i=0;i<count;i++)if(!order.plan(id))return order.failure;
            d.paused=false;d.notifyDone=notifyDone;d.resetDispatch();
              d.recipes.addAll(order.queue);d.totalSteps=d.recipes.size();d.setChanged();
              if(g.controller!=null){
                  g.controller.orders.addFirst(id);
                  if(g.controller.orders.size()>48)g.controller.orders.removeLast();
              }
            return "Pedido aceito · "+d.recipes.size()+" etapas";
        }
        return "Instale um servidor de cálculo ou aguarde a fila";
    }

    // Never fabricate a refund for contents already accepted by another machine.
    static String cancel(Device worker){
        worker.notifyDone=false;worker.paused=false;
        if(worker.furnace!=null && !worker.recipes.isEmpty()){
            worker.recipes.subList(1,worker.recipes.size()).clear();worker.totalSteps=1;
            worker.setChanged();return "Última etapa em andamento. Aguardando retorno";
        }
        if(worker.legacyOrder())Grid.invalidate();
        worker.recipes.clear();worker.resetDispatch();return "Pedido cancelado";
    }
    private static void finishStep(Grid g,Device rack){
        var id=rack.recipes.removeFirst();
        if(rack.is("compute_shelf")&&rack.recipes.isEmpty())Grid.invalidate();
        if(rack.recipes.isEmpty() && rack.notifyDone){
            rack.notifyDone=false;
            var player=g.level.getServer().getPlayerList().getPlayer(rack.owner);
            if(player!=null)player.displayClientMessage(net.minecraft.network.chat.Component.literal("Nexus · Pedido concluído · ")
                .append(recipe(g,id).getResultItem(g.level.registryAccess()).getHoverName()),true);
        }
        rack.setChanged();
    }
    // Workers run on the controller billing cycle. External machines keep their original cadence.
    static final int FAB_TICKS=10;
    static void tick(Grid g,Device rack){
        if(rack.paused || rack.recipes.isEmpty() || g.level.getGameTime()%FAB_TICKS!=0)return;
        String id=rack.recipes.getFirst();
        var current=recipe(g,id);
        if(current==null)return;
        if(current instanceof AbstractCookingRecipe && g.level.getGameTime()%20!=0)return;
        if(current instanceof MachinePattern task){
            int speed=g.active.stream().filter(n->n.is("provider")&&n.recipes.contains(id))
                .mapToInt(Device::providerSpeed).min().orElse(1);
            for(int i=0;i<speed;i++){
                int before=rack.sent+ rack.collected;
                if(task.step(g,rack,id)){finishStep(g,rack);break;}
                if(rack.sent+rack.collected==before)break;
            }
            return;
        }
        if(current instanceof AbstractCookingRecipe smelting){
            smelt(g,rack,id,smelting);
            return;
        }
        // Every lane must claim a different physical fabricator. Process dependencies in order.
        int width=ServerRack.lanes(rack);
        for(int n=0;n<width && !rack.recipes.isEmpty();n++){
            String next=rack.recipes.getFirst();
            if(n!=0 && (next.startsWith("!") || recipe(g,next) instanceof AbstractCookingRecipe))break;
            if(!fabricate(g,rack,next))break;
        }
    }
    private static boolean fabricate(Grid g,Device rack,String id){
        for(var provider:g.active)if(provider.is("provider") && provider.recipes.contains(id)){
            var neighbors=g.active.stream().filter(fab->fab.is("fabricator")
                    && provider.serves(fab.getBlockPos()) && fab.getBlockPos().distManhattan(provider.getBlockPos())==1).toList();
            if(neighbors.isEmpty())continue;
            if(provider.dispatchTick!=g.level.getGameTime()){
                provider.dispatchTick=g.level.getGameTime();
                provider.dispatched=0;
            }
            if(provider.dispatched>=4+provider.cards("acceleration_card"))continue;
            for(int i=0;i<neighbors.size();i++){
                int slot=(provider.nextFab+i)%neighbors.size();
                var fab=neighbors.get(slot);
                if(fab.activeUntil>=g.level.getGameTime())continue;
                if(craft(g,id)){
                    fab.activeUntil=g.level.getGameTime()+FAB_TICKS-1;fab.setChanged();
                    provider.nextFab=(slot+1)%neighbors.size();
                    provider.dispatched++;
                    finishStep(g,rack);
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    private static void smelt(Grid g,Device rack,String id,AbstractCookingRecipe recipe){
        var result=recipe.getResultItem(g.level.registryAccess());
        if(result.isEmpty())return;
        var disks=g.disks();
        for(var provider:g.active)if(provider.is("provider") && provider.recipes.contains(id)){
            for(var dir:net.minecraft.core.Direction.values()){
                var pos=provider.getBlockPos().relative(dir);
                if(!provider.serves(pos))continue;
                if(!g.level.hasChunkAt(pos) || !(g.level.getBlockEntity(pos) instanceof
                        net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity oven))continue;
                if(recipe instanceof BlastingRecipe && !(oven instanceof net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity)
                    || recipe instanceof SmokingRecipe && !(oven instanceof net.minecraft.world.level.block.entity.SmokerBlockEntity)
                    || recipe instanceof SmeltingRecipe && !(oven instanceof net.minecraft.world.level.block.entity.FurnaceBlockEntity))continue;
                if(rack.furnace!=null){
                    if(!rack.furnace.equals(pos))continue;
                    var ready=oven.getItem(2);
                    if(!ItemStack.isSameItemSameComponents(result,ready) || ready.getCount()<result.getCount()
                            || Grid.add(disks,result,g.level,true)!=result.getCount())return;
                    var taken=oven.removeItem(2,result.getCount());
                    if(taken.isEmpty())return;
                    Grid.add(disks,taken,g.level,false);
                    oven.setChanged();g.store.setDirty();
                    rack.furnace=null;finishStep(g,rack);return;
                }
                if(!oven.getItem(0).isEmpty() || !oven.getItem(2).isEmpty()
                        || g.active.stream().anyMatch(d->pos.equals(d.furnace)))continue;
                for(var disk:disks)for(var e:disk.entries){
                    if(e.sample.isEmpty() || !recipe.matches(new SingleRecipeInput(e.sample),g.level))continue;
                    rack.furnace=pos;
                    oven.setItem(0,e.sample.copyWithCount(1));
                    disk.take(e,1);
                    rack.setChanged();oven.setChanged();g.store.setDirty();return;
                }
            }
        }
    }

    /** Bounded depth-first plan. A failure discards all tentative inventory changes. */
    private static final class Planner {
        final Grid grid;
        final Map<String,ItemStack> outputs=new LinkedHashMap<>();
        final Map<String,Recipe<?>> recipes=new HashMap<>();
        final Map<Ingredient,List<String>> alternatives=new IdentityHashMap<>();
        Recipe<?> resolve(String id){return recipes.computeIfAbsent(id,k->recipe(grid,k));}
        final List<String> queue=new ArrayList<>();
        final Set<String> path=new HashSet<>();
        final List<Storage.Disk> virtual;
        final Map<ResourceLocation,Long> chemicals=new HashMap<>(),fluids=new HashMap<>();
        String failure="Materiais ou espaço insuficientes";
        final int limit;
        Planner(Grid g,int limit){
            this.limit=limit;
            grid=g;
            virtual=new ArrayList<>(g.disks().stream().map(Storage.Disk::fork).toList());
            for(var d:g.active)if(d.is("provider"))for(String id:d.recipes){
                var recipe=resolve(id);
                if(recipe!=null)outputs.put(id,recipe.getResultItem(g.level.registryAccess()));
            }
        }
        // Reconstruct claims from persisted queues, never from transient GUI state.
        // Credits from an unfinished step belong only to that queue.
        boolean reservePending(){
            var cache=recipes;
            for(var worker:grid.active){
                if(!worker.compute() || worker.recipes.isEmpty())continue;
                var credit=new ArrayList<ItemStack>();
                boolean first=true;
                for(String id:worker.recipes){
                    var r=cache.computeIfAbsent(id,key->recipe(grid,key));
                    if(r==null)return false;
                    boolean dispatched=first && worker.furnace!=null;
                    first=false;
                    if(r instanceof MachinePattern m){
                        if(m.fluid!=null)fluids.computeIfAbsent(m.fluid,k->ProcessFluid.available(grid,k));
                        if(m.chemical!=null)chemicals.computeIfAbsent(m.chemical,k->Infusion.available(grid,k));
                        if(m.fluid!=null)fluids.compute(m.fluid,(k,v)->Math.max(0L,v-Math.max(0,m.volume-(dispatched?worker.fluidSent:0))));
                        if(m.chemical!=null)chemicals.compute(m.chemical,(k,v)->Math.max(0L,v-Math.max(0,m.dose-(dispatched?worker.delivered:0))));
                        int sent=dispatched?worker.sent:0;
                        for(int j=sent;j<m.parts.size();j++){
                            var part=m.parts.get(j);
                            var medium=ProcessResource.of(part);
                            if(medium!=null){
                                int need=medium.amount()-(dispatched && j==sent?worker.partSent:0);
                                var stock=medium.gas()?chemicals:fluids;
                                long have=stock.computeIfAbsent(medium.key(),k->medium.available(grid));
                                stock.put(medium.key(),Math.max(0L,have-need));continue;
                            }
                            int amount=part.getCount()-(dispatched && j==sent?worker.partSent:0);
                            claim(credit,s->ItemStack.isSameItemSameComponents(part,s),amount);
                        }
                        int collected=dispatched?worker.collected:0;
                        for(int j=collected;j<m.outputs.size();j++){
                            var out=m.outputs.get(j);
                            if(ProcessResource.of(out)!=null)continue;
                            int amount=out.getCount()-(dispatched && j==collected?worker.partReceived:0);
                            if(amount>0)credit(credit,out,amount);
                        }
                    }else{
                        if(!dispatched)for(var ingredient:inputs(r))
                            if(!ingredient.isEmpty())claim(credit,ingredient::test,1);
                        var out=r.getResultItem(grid.level.registryAccess());
                        if(!out.isEmpty())credit(credit,out,out.getCount());
                    }
                }
            }
            return true;
        }
        private static void credit(List<ItemStack> pool,ItemStack item,int n){
            for(var s:pool)if(ItemStack.isSameItemSameComponents(s,item)){s.grow(n);return;}
            pool.add(item.copyWithCount(n));
        }
        private void claim(List<ItemStack> pool,java.util.function.Predicate<ItemStack> matches,int n){
            for(var s:pool){
                if(n<=0)return;
                if(s.isEmpty() || !matches.test(s))continue;
                int used=Math.min(n,s.getCount());s.shrink(used);n-=used;
            }
            if(n<=0)return;
            for(var disk:virtual){
                for(int i=0;i<disk.entries.size() && n>0;){
                    var e=disk.entries.get(i);
                    if(e.sample.isEmpty() || !matches.test(e.sample)){i++;continue;}
                    int used=(int)Math.min(e.count,n);
                    if(used<=0){i++;continue;}
                    boolean removed=used==e.count;
                    disk.take(e,used);n-=used;
                    if(!removed)i++;
                }
                if(n==0)return;
            }
        }
        // Bound speculative work independently of the committed Basic queue.
        int attempts;
        boolean plan(String id){
            if(++attempts>limit*2){failure="Limite de alternativas do pedido atingido";return false;}
            if(queue.size()>=limit || path.size()>=16){failure="Limite do servidor excedido";return false;}
            if(!outputs.containsKey(id)){failure="Provedor indisponível";return false;}
            if(resolve(id) instanceof MachinePattern task && task.chemical!=null){
                long available=chemicals.computeIfAbsent(task.chemical,key->Infusion.available(grid,key));
                if(available<task.dose){failure="Faltam "+(task.dose-available)+" mB · "+task.chemical;return false;}
                chemicals.put(task.chemical,available-task.dose);
            }
            if(resolve(id) instanceof MachinePattern task && task.fluid!=null){
                long available=fluids.computeIfAbsent(task.fluid,key->ProcessFluid.available(grid,key));
                if(available<task.volume){failure="Faltam "+(task.volume-available)+" mB · "+task.fluid;return false;}
                fluids.put(task.fluid,available-task.volume);
            }
            if(!path.add(id)){failure="Ciclo entre padrões";return false;}
            try{
                if(!execute(grid,id,virtual,this))return false;
                if(queue.size()>=limit){failure="Limite do servidor excedido";return false;}
            }finally{path.remove(id);}
            queue.add(id);
            return true;
        }
        boolean supply(Ingredient ingredient){return supply(ingredient,null);}
        boolean supply(Ingredient ingredient,ItemStack exact){
            var candidates=new ArrayList<String>();
            var matching=alternatives.computeIfAbsent(ingredient,filter->outputs.entrySet().stream()
                .filter(e->filter.test(e.getValue())).map(Map.Entry::getKey).toList());
            var medium=exact==null?null:ProcessResource.of(exact);
            for(var option:matching){
                if(path.contains(option))continue;
                var output=outputs.get(option);
                if(medium!=null){
                    var made=ProcessResource.of(output);
                    if(made!=null && made.gas()==medium.gas() && made.key().equals(medium.key()))candidates.add(option);
                }else if(exact==null || ItemStack.isSameItemSameComponents(exact,output))candidates.add(option);
            }
            if(candidates.isEmpty()){failure="Falta insumo ou padrão sem ciclo";return false;}
            // Only intermediate ingredients can use another registered pattern.
            // Keep the list identity: parent frames hold a reference to virtual.
            for(int i=0;i<candidates.size()-1;i++){
                if(attempts>=limit*2){failure="Limite de alternativas do pedido atingido";return false;}
                int checkpoint=queue.size();
                var disks=new ArrayList<>(virtual);
                var savedChemicals=new HashMap<>(chemicals);
                var savedFluids=new HashMap<>(fluids);
                var previousFailure=failure;
                virtual.replaceAll(Storage.Disk::fork);
                if(plan(candidates.get(i)))return true;
                Collections.copy(virtual,disks);
                queue.subList(checkpoint,queue.size()).clear();
                chemicals.clear();chemicals.putAll(savedChemicals);
                fluids.clear();fluids.putAll(savedFluids);
                failure=previousFailure;
            }
            return plan(candidates.getLast());
        }
    }

    /** Validate the real recipe on copies. Consumption and all return stacks commit together. */
    static boolean craft(Grid g,String id){
        if(recipe(g,id)==null || recipe(g,id) instanceof AbstractCookingRecipe)return false;
        var real=g.disks();
        var work=real.stream().map(Storage.Disk::fork).toList();
        if(!execute(g,id,work,null))return false;
        for(int i=0;i<real.size();i++){
            if(real.get(i).entries==work.get(i).entries)continue;
            real.get(i).replace(work.get(i).entries);
        }
        g.store.setDirty();
        return true;
    }
    private static boolean execute(Grid g,String id,List<Storage.Disk> work,Planner plan){
        Recipe<?> recipe=plan==null?recipe(g,id):plan.resolve(id);
        if(recipe==null)return false;
        var items=new ArrayList<ItemStack>();
        for(var ingredient:inputs(recipe)){
            if(ingredient.isEmpty()){items.add(ItemStack.EMPTY);continue;}
            if(recipe instanceof MachinePattern task){
                var target=task.parts.get(items.size());
                var medium=ProcessResource.of(target);
                if(medium!=null){
                    if(plan==null)return false;
                    var stock=medium.gas()?plan.chemicals:plan.fluids;
                    long available=stock.computeIfAbsent(medium.key(),k->medium.available(g));
                    while(available<medium.amount()){
                        if(!plan.supply(ingredient,target))return false;
                        long after=stock.getOrDefault(medium.key(),0L);
                        if(after<=available)return false;
                        available=after;
                    }
                    stock.put(medium.key(),available-medium.amount());items.add(target.copy());continue;
                }
                int missing=target.getCount();
                while(missing>0){
                    for(var disk:work){
                        var e=disk.find(target);
                        if(e==null)continue;
                        int n=(int)Math.min(missing,e.count);
                        disk.take(e,n);missing-=n;
                        if(missing==0)break;
                    }
                    if(missing>0 && (plan==null || !plan.supply(ingredient,target)))return false;
                }
                items.add(target.copy());continue;
            }
            boolean found=false;
            for(int attempt=0;attempt<2;attempt++){
                int required=1;
                search:for(var disk:work)for(var entry:disk.entries){
                    if(entry.count>=required && !entry.sample.isEmpty() && ingredient.test(entry.sample)){
                        items.add(entry.sample.copyWithCount(1));
                        disk.take(entry,required);
                        found=true;
                        break search;
                    }
                }
                if(found || plan==null || attempt==1 || !plan.supply(ingredient))break;
            }
            if(!found)return false;
        }
        if(items.isEmpty() || items.size()>9)return false;
        if(recipe instanceof MachinePattern task){
            if(plan==null)return false;
            for(var out:task.outputs){
                var medium=ProcessResource.of(out);
                if(medium==null){
                    if(Grid.add(work,out,g.level,false)!=out.getCount())return false;
                }else{
                    var stock=medium.gas()?plan.chemicals:plan.fluids;
                    long have=stock.computeIfAbsent(medium.key(),k->medium.available(g));
                    stock.put(medium.key(),have+medium.amount());
                }
            }
            return true;
        }
        if(recipe instanceof AbstractCookingRecipe smelting){
            var input=new SingleRecipeInput(items.getFirst());
            if(plan==null || !smelting.matches(input,g.level))return false;
            var result=smelting.assemble(input,g.level.registryAccess());
            return !result.isEmpty() && Grid.add(work,result,g.level,false)==result.getCount();
        }
        if(recipe instanceof StonecutterRecipe cutter){
            var input=new SingleRecipeInput(items.getFirst());
            if(!cutter.matches(input,g.level))return false;
            var out=cutter.assemble(input,g.level.registryAccess());
            return !out.isEmpty() && Grid.add(work,out,g.level,false)==out.getCount();
        }
        if(recipe instanceof SmithingTransformRecipe smith && items.size()==3){
            var input=new SmithingRecipeInput(items.get(0),items.get(1),items.get(2));
            if(!smith.matches(input,g.level))return false;
            var out=smith.assemble(input,g.level.registryAccess());
            return !out.isEmpty() && Grid.add(work,out,g.level,false)==out.getCount();
        }
        if(!(recipe instanceof CraftingRecipe craft))return false;
        int width=recipe instanceof ShapedRecipe shaped?shaped.getWidth():Math.min(items.size(),3);
        if(width<1 || width>3)return false;
        while(items.size()%width!=0)items.add(ItemStack.EMPTY);
        var input=CraftingInput.of(width,items.size()/width,items);
        if(!craft.matches(input,g.level))return false;
        var result=craft.assemble(input,g.level.registryAccess());
        if(result.isEmpty() || Grid.add(work,result,g.level,false)!=result.getCount())return false;
        for(var rest:craft.getRemainingItems(input))
            if(!rest.isEmpty() && Grid.add(work,rest,g.level,false)!=rest.getCount())return false;
        return true;
    }
}
