package dev.nexusstorage;

import dev.nexusstorage.core.DiskPolicy;
import java.util.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-owned storage shared by all dimensions. Preserve unreadable records verbatim. */
final class Storage extends SavedData {
    static final String ID="nexus_disk";
    private static final String NAME="nexus_disks";
    private static final Factory<Storage> FACTORY=new Factory<>(Storage::new,Storage::load);
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    boolean locked;
    final Map<UUID,Disk> disks = new LinkedHashMap<>();
    private final Map<UUID,java.lang.ref.WeakReference<Device>> live = new HashMap<>();
    final Set<UUID> retired = new HashSet<>();
    private final Map<UUID,List<Entry>> recovery = new HashMap<>();
    private static final int RECOVERY_LIMIT=54;

    int pending(UUID owner){return recovery.getOrDefault(owner,List.of()).size();}
    boolean hold(UUID owner,ItemStack stack,ServerLevel level){
        if(locked)return false;
        if(stack.isEmpty())return true;
        if(pending(owner)>=RECOVERY_LIMIT || Nexus.tier(stack)>=0)return false;
        recovery.computeIfAbsent(owner,x->new ArrayList<>()).add(encode(stack,level));
        setDirty();
        return true;
    }
    List<Entry> retained(UUID owner){return List.copyOf(recovery.getOrDefault(owner,List.of()));}
    int recover(UUID owner,Entry e,Grid grid){
        var items=recovery.get(owner);
        if(items==null || !items.contains(e) || e.sample.isEmpty() || grid.store!=this
                || grid.controller==null || !owner.equals(grid.controller.owner)
                || !grid.online(grid.controller))return 0;
        int transferred=grid.deposit(e.sample.copyWithCount((int)e.count));
        e.count-=transferred;
        if(e.count==0)items.remove(e);
        if(items.isEmpty())recovery.remove(owner);
        if(transferred>0)setDirty();
        return transferred;
    }
    static Storage get(ServerLevel level) {
        var manager=level.getServer().overworld().getDataStorage();
        Storage loaded=manager.get(FACTORY,NAME);
        if(loaded!=null)return loaded;
        Path file=level.getServer().getWorldPath(LevelResource.ROOT).resolve("data/"+NAME+".dat");
        Storage result=missing(file);
        manager.set(NAME,result);
        return result;
    }
    static Storage missing(Path file){
        Storage result=new Storage();
        result.locked=!Files.notExists(file,LinkOption.NOFOLLOW_LINKS);
        if(result.locked)LOG.warn("Nexus storage disabled to protect unreadable file {}",file);
        return result;
    }
    @Override public void save(java.io.File file,HolderLookup.Provider registries){
        if(locked || !isDirty())return;
        Path target=file.toPath().toAbsolutePath();
        try {
            CompoundTag root=NbtUtils.addCurrentDataVersion(new CompoundTag());
            root.put("data",save(new CompoundTag(),registries));
            Path temp=Files.createTempFile(target.getParent(),"nexus_disks-", ".tmp");
            try {
                NbtIo.writeCompressed(root,temp);
                try(var channel=FileChannel.open(temp,StandardOpenOption.WRITE)){channel.force(true);}
                // Preserve the last complete generation without ever rolling a live world back.
                if(Files.isRegularFile(target,LinkOption.NOFOLLOW_LINKS)&&Files.size(target)>0){
                    Path backup=target.resolveSibling(target.getFileName()+".previous");
                    Path stage=Files.createTempFile(target.getParent(),"nexus_backup-", ".tmp");
                    try{
                        Files.copy(target,stage,StandardCopyOption.REPLACE_EXISTING);
                        try(var channel=FileChannel.open(stage,StandardOpenOption.WRITE)){channel.force(true);}
                        Files.move(stage,backup,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                    }finally{Files.deleteIfExists(stage);}
                }
                Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                setDirty(false);
            } finally {Files.deleteIfExists(temp);}
        } catch(java.io.IOException ex){
            LOG.error("Nexus storage could not be saved to {}",target,ex);
        }
    }

    static UUID id(ItemStack item) {
        var tag=item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        return tag.hasUUID(ID)?tag.getUUID(ID):null;
    }
    static final class Entry {
        final CompoundTag raw;
        final ItemStack sample;
        long count;
        Entry(CompoundTag raw, ItemStack sample, long count) {
            this.raw=raw;
            this.sample=sample;
            this.count=count;
        }
        Entry copy(){ return new Entry(raw,sample,count); }
    }
    static final class Disk {
        final UUID id, owner;
        final int tier;
        final DiskPolicy policy;
        CompoundTag partition;
        int routingPriority; // Current mounting drive, not part of disk identity or saved data.
        String mount="";
        List<Entry> entries=new ArrayList<>();
        long revision;
        Disk(UUID id, UUID owner,int tier) {
            this.id=id;
            this.owner=owner;
            this.tier=tier;
            policy=DiskPolicy.tier(tier);
        }
        private long units;
        private int countedSize;
        private List<Entry> counted;
        long total(){
            if(counted!=entries || countedSize!=entries.size()){
                units=0;
                for(var e:entries)units=Math.addExact(units,e.count);
                counted=entries;countedSize=entries.size();
            }
            return units;
        }
        // Short-lived, server-thread transaction. Detach only a disk actually written.
        private boolean shared;
        Disk fork(){
            var d=new Disk(id,owner,tier);
            d.partition=partition;d.routingPriority=routingPriority;d.entries=entries;d.shared=true;
            d.units=total();d.counted=entries;d.countedSize=entries.size();
            return d;
        }
        private void detach(){
            if(!shared)return;
            var original=entries;
            entries=new ArrayList<>(original.size());
            for(var e:original)entries.add(e.copy());
            shared=false;
            indexed=null;lookup.clear();
        }
        long bytes(){ return policy.used(entries.size(),total()); }
        Disk copy(){
            Disk d=new Disk(id,owner,tier);d.partition=partition;d.routingPriority=routingPriority;
            for(var e:entries)d.entries.add(e.copy());
            return d;
        }
        // Samples are immutable snapshots. Replacing a list on commit invalidates its index.
        private record Key(ItemStack stack){
            @Override public int hashCode(){return ItemStack.hashItemAndComponents(stack);}
            @Override public boolean equals(Object x){
                return x instanceof Key k && ItemStack.isSameItemSameComponents(stack,k.stack);
            }
        }
        void replace(List<Entry> replacement){
            entries=replacement;indexed=null;counted=null;lookup.clear();
            revision++;
        }
        private int indexedSize;
        private List<Entry> indexed;
        private final Map<Key,Entry> lookup=new java.util.HashMap<>();
        Entry find(ItemStack sample){
            if(entries.size()>=32){
                if(indexed!=entries || indexedSize!=entries.size()){
                    lookup.clear();
                    for(var e:entries)if(!e.sample.isEmpty())lookup.putIfAbsent(new Key(e.sample),e);
                    indexed=entries;indexedSize=entries.size();
                }
                return lookup.get(new Key(sample));
            }
            for(var e:entries) if(!e.sample.isEmpty() && ItemStack.isSameItemSameComponents(sample,e.sample)) return e;
            return null;
        }
        long fit(ItemStack sample, long requested){
            if(sample.isEmpty() || requested<=0 || Nexus.tier(sample)>=0) return 0;
            int n=entries.size()+(find(sample)==null?1:0);
            if(n>policy.maxTypes())return 0;
            return Math.clamp((policy.capacity()-n*policy.bytesPerType())*8-total(),0L,requested);
        }
        long put(Entry item){
            if(partition!=null&&!partition.equals(item.raw))return 0;
            long n=fit(item.sample,item.count);
            if(n==0)return 0;
            detach();
            long before=total();
            var e=find(item.sample);
            if(e==null){
                e=new Entry(item.raw,item.sample,n);entries.add(e);
                if(indexed==entries){lookup.put(new Key(e.sample),e);indexedSize=entries.size();}
            }
            else e.count+=n;
            units=before+n;countedSize=entries.size();
            revision++;
            return n;
        }
        void take(Entry entry,long n){
            if(n<=0 || entry.count<n || !entries.contains(entry))throw new IllegalArgumentException();
            if(shared){
                int i=entries.indexOf(entry);detach();entry=entries.get(i);
            }
            units=total()-n;
            entry.count-=n;
            if(entry.count==0){entries.remove(entry);if(indexed==entries){lookup.remove(new Key(entry.sample));indexedSize=entries.size();}}
            revision++;
        }
    }
    static Entry encode(ItemStack stack, ServerLevel level){
        var sample=stack.copyWithCount(1);
        return new Entry((CompoundTag)sample.save(level.registryAccess()),sample,stack.getCount());
    }
    record Preview(UUID from,UUID to,long sourceRevision,long targetRevision,long moved,long left){}
    private static Preview plan(Disk from,Disk to,Disk a,Disk b){
        if(from.id.equals(to.id) || !from.owner.equals(to.owner))throw new IllegalArgumentException();
        long moved=0;
        // Existing variants take precedence. A full type table can still accept those.
        for(boolean existing:new boolean[]{true,false}){
            for(var entry:List.copyOf(a.entries)){
                if(entry.sample.isEmpty() || (b.find(entry.sample)!=null)!=existing)continue;
                long n=b.put(entry);
                if(n>0){ a.take(entry,n); moved+=n; }
            }
        }
        return new Preview(from.id,to.id,from.revision,to.revision,moved,a.total());
    }
    Preview preview(Disk from,Disk to){ return plan(from,to,from.copy(),to.copy()); }
    boolean confirm(Disk from,Disk to,Preview expected){
        if(from==null || to==null || expected==null || expected.moved<=0 ||
           disks.get(from.id)!=from || disks.get(to.id)!=to || from.mount.isEmpty() || to.mount.isEmpty())return false;
        var a=from.copy();
        var b=to.copy();
        if(!plan(from,to,a,b).equals(expected))return false;
        from.replace(a.entries);
        to.replace(b.entries);
        setDirty();
        return true;
    }

    Disk insert(Device drive,int slot,ItemStack item){
        if(locked || !drive.drive() || Nexus.tier(item)<0 || !drive.bays[slot].isEmpty())return null;
        UUID key=id(item);
        if(key==null){
            if(item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().contains(ID))return null;
            UUID fresh=UUID.randomUUID();
            CustomData.update(DataComponents.CUSTOM_DATA,item,t->t.putUUID(ID,fresh));
            key=fresh;
            disks.put(key,new Disk(key,drive.owner,Nexus.tier(item)));
        }
        var disk=disks.get(key);
        if(disk==null || !disk.owner.equals(drive.owner) || disk.tier!=Nexus.tier(item)
                || !disk.mount.isEmpty())return null;
        disk.mount=drive.location(slot);
        live.put(key,new java.lang.ref.WeakReference<>(drive));
        drive.bays[slot]=item.copyWithCount(1);
        item.shrink(1);
        drive.setChanged();
        setDirty();
        return disk;
    }
    Disk mounted(Device drive,int slot){
        UUID key=id(drive.bays[slot]);
        var disk=disks.get(key);
        if(disk==null || !disk.owner.equals(drive.owner) || !disk.mount.equals(drive.location(slot))
                || disk.tier!=Nexus.tier(drive.bays[slot]))return null;
        Device previous=live.containsKey(key)?live.get(key).get():null;
        if(previous!=null && previous!=drive && !previous.isRemoved())return null;
        if(previous!=drive)live.put(key,new java.lang.ref.WeakReference<>(drive));
        return disk;
    }
    boolean dismantle(Device drive,int slot,UUID expected){
        Disk d=mounted(drive,slot);
        if(d==null || !d.id.equals(expected) || !d.entries.isEmpty())return false;
        eject(drive,slot);
        disks.remove(d.id);
        retired.add(d.id);
        setDirty();
        return true;
    }
    ItemStack eject(Device drive,int slot){
        var disk=mounted(drive,slot);
        if(disk!=null){
            disk.mount="";
            disk.revision++;
            live.remove(disk.id);
            setDirty();
        }
        var item=drive.bays[slot];
        drive.bays[slot]=ItemStack.EMPTY;
        drive.setChanged();
        return item;
    }

    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider registries){
        root.putInt("format",1);
        ListTag removed=new ListTag();
        retired.forEach(id->removed.add(NbtUtils.createUUID(id)));
        root.put("retired",removed);
        ListTag pending=new ListTag();
        recovery.forEach((owner,items)->items.forEach(e->{
            var record=new CompoundTag();
            record.putUUID("owner",owner);
            record.put("item",e.raw.copy());
            record.putLong("units",e.count);
            pending.add(record);
        }));
        root.put("recovery",pending);
        ListTag list=new ListTag();
        for(var d:disks.values()){
            CompoundTag tag=new CompoundTag();
            tag.putUUID("id",d.id);
            tag.putUUID("owner",d.owner);
            tag.putInt("tier",d.tier);
            tag.putString("mount",d.mount);
            if(d.partition!=null)tag.put("partition",d.partition.copy());
            ListTag entries=new ListTag();
            for(var e:d.entries){
                CompoundTag value=new CompoundTag();
                value.put("item",e.raw.copy());
                value.putLong("units",e.count);
                entries.add(value);
            }
            tag.put("entries",entries);
            list.add(tag);
        }
        root.put("disks",list);
        return root;
    }
    private static void requireList(CompoundTag root,String key,int type){
        if(!(root.get(key) instanceof ListTag list) || (!list.isEmpty() && list.getElementType()!=type))
            throw new IllegalStateException("Invalid Nexus list "+key);
    }
    static Storage load(CompoundTag root,HolderLookup.Provider registries){
        if(root.getInt("format")!=1 || !root.contains("disks",Tag.TAG_LIST))
            throw new IllegalStateException("Unsupported Nexus disk format");
        Storage storage=new Storage();
        requireList(root,"disks",Tag.TAG_COMPOUND);
        requireList(root,"retired",Tag.TAG_INT_ARRAY);
        requireList(root,"recovery",Tag.TAG_COMPOUND);
        for(var tag:root.getList("retired",Tag.TAG_INT_ARRAY))storage.retired.add(NbtUtils.loadUUID(tag));
        for(var tag:root.getList("recovery",Tag.TAG_COMPOUND)){
            var record=(CompoundTag)tag;
            var raw=record.getCompound("item").copy();
            if(raw.isEmpty())throw new IllegalStateException("Missing recovery item");
            long units=record.getLong("units");
            if(units<1 || units>Integer.MAX_VALUE)throw new IllegalStateException("Invalid recovery amount");
            var sample=ItemStack.parse(registries,raw.copy()).orElse(ItemStack.EMPTY);
            storage.recovery.computeIfAbsent(record.getUUID("owner"),k->new ArrayList<>()).add(new Entry(raw,sample,units));
        }
        for(var raw:root.getList("disks",Tag.TAG_COMPOUND)){
            var t=(CompoundTag)raw;
            requireList(t,"entries",Tag.TAG_COMPOUND);
            if(!t.contains("tier",Tag.TAG_INT) || !t.contains("mount",Tag.TAG_STRING))
                throw new IllegalStateException("Missing Nexus disk fields");
            var d=new Disk(t.getUUID("id"),t.getUUID("owner"),t.getInt("tier"));
            d.mount=t.getString("mount");
            if(t.contains("partition"))d.partition=t.getCompound("partition").copy();
            for(var item:t.getList("entries",Tag.TAG_COMPOUND)){
                var data=(CompoundTag)item;
                var sample=data.getCompound("item").copy();
                if(sample.isEmpty())throw new IllegalStateException("Missing Nexus item");
                long units=data.getLong("units");
                if(units<=0)throw new IllegalStateException("Invalid amount");
                ItemStack parsed=ItemStack.parse(registries,sample.copy()).orElse(ItemStack.EMPTY);
                d.entries.add(new Entry(sample,parsed,units));
            }
            if(d.entries.size()>d.policy.maxTypes() || storage.retired.contains(d.id) || d.bytes()>d.policy.capacity() || storage.disks.put(d.id,d)!=null)
                throw new IllegalStateException("Invalid Nexus disk");
        }
        return storage;
    }
}
