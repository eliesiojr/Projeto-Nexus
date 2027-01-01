package dev.nexusstorage.core;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static dev.nexusstorage.core.Network.*;
import static dev.nexusstorage.core.Ledger.*;
import static java.util.UUID.randomUUID;
import dev.nexusstorage.core.ClusterLinks.*;
import static dev.nexusstorage.core.ClusterLinks.Socket.*;
import static dev.nexusstorage.core.ClusterLinks.Section.*;

public final class RuleChecks {
    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try { action.run(); }
        catch (RuntimeException e) {
            if (type.isInstance(e)) return;
            throw e;
        }
        throw new AssertionError("Expected " + type.getName());
    }

    private static void links() {
        var links = new ClusterLinks();
        UUID hub=randomUUID(), other=randomUUID(), server=randomUUID();
        var first=new Endpoint(hub,CENTRAL_LINK,1);
        var second=new Endpoint(hub,CENTRAL_LINK,2);
        var remote=new Endpoint(other,CENTRAL_LINK,1);
        var node=new Endpoint(server,SERVER_LINK,1);
        var another=new Endpoint(randomUUID(),SERVER_LINK,1);
        var fiber=List.of(FIBER);
        check(links.capacity(hub,Map.of())==0);
        expect(IllegalArgumentException.class,()->new Endpoint(hub,CENTRAL_LINK,5));
        check(links.connect(first,remote,fiber)==Result.WRONG_ENDPOINTS);
        check(links.connect(node,another,fiber)==Result.WRONG_ENDPOINTS);
        for (var socket:List.of(DATA,POWER))
            check(links.connect(first,new Endpoint(server,socket,1),fiber)==Result.WRONG_ENDPOINTS);
        for (var section:List.of(COPPER,SWITCH,BRANCH))
            check(links.connect(first,node,List.of(FIBER,section))==Result.INVALID_PATH);
        check(links.connect(first,node,List.of())==Result.INVALID_PATH);
        check(links.connect(node,first,fiber)==Result.CONNECTED);
        check(links.connect(first,node,fiber)==Result.UNCHANGED);
        check(links.connect(second,node,fiber)==Result.SERVER_BUSY);
        check(links.connect(first,another,fiber)==Result.PORT_BUSY);
        check(links.capacity(hub,Map.of())==0);
        check(links.connect(remote,node,fiber)==Result.SERVER_BUSY);
        check(links.connect(second,another,List.of(ADVANCED_FIBER,QUANTUM_FIBER))==Result.CONNECTED);
        check(links.capacity(hub,Map.of(server,128,another.device(),256))==384);
        var online=new HashMap<UUID,Integer>();
        online.put(server,2048);
        online.put(another.device(),2048);
        for(int i=3;i<=4;i++) {
            var extra=new Endpoint(randomUUID(),SERVER_LINK,1);
            check(links.connect(new Endpoint(hub,CENTRAL_LINK,i),extra,fiber)==Result.CONNECTED);
            online.put(extra.device(),2048);
        }
        check(links.capacity(hub,online)==8192);
        check(!links.disconnect(first,another.device()));
        check(links.disconnect(first,server));
        check(links.capacity(hub,online)==6144);
        check(links.connect(remote,node,fiber)==Result.CONNECTED);
        System.out.println("PASS automatic LINK, exclusive membership, fiber and DATA separation");
    }

    public static void main(String[] args) throws Exception {
        Pg25Checks.run();
        links();
        var cpu = new Segment("CPU", 128, 80);
        var port = new Segment("NIC", 64, 28);
        var small = evaluate(List.of(cpu, port, new Segment("CAT7", 32, 28)), 8);
        check(small.afterRequest() == -4 && small.firstBlocker().orElseThrow().equals("CAT7"));
        var large = evaluate(List.of(cpu, port, new Segment("CAT8", 64, 28)), 8);
        check(large.accepted() && large.afterRequest() == 28);
        var workshop=SwitchModel.DATA.distribution(64,List.of(24,16,12));
        check(workshop.free()==12);
        var busy=SwitchModel.DATA.distribution(512,List.of(256,128,128));
        check(!evaluate(List.of(busy,SwitchModel.DATA.distribution(512,List.of())),1).accepted());
        check(SwitchModel.DATA.distribution(64,List.of()).free()==64);
        check(SwitchModel.DATA.distribution(512,List.of()).free()==512);
        check(SwitchModel.DATA.distribution(512,Collections.nCopies(5,1)).free()==507);
        check(SwitchModel.DATA.distribution(512,Collections.nCopies(4,1)).free()==508);
        expect(IllegalArgumentException.class,()->SwitchModel.DATA.distribution(512,List.of(512,1)));
        expect(IllegalArgumentException.class,()->SwitchModel.DATA.distribution(32,Collections.nCopies(6,0)));
        expect(IllegalArgumentException.class,()->SwitchModel.DATA.distribution(1024,List.of()));
        System.out.println("PASS single DATA input, shared output loads and switch limits");
        check(local(128, List.of(64,64,64)) == 128);
        check(cluster(Collections.nCopies(4,local(2048, Collections.nCopies(4,512)))) == 8192);
        expect(IllegalArgumentException.class, () -> cluster(Collections.nCopies(5,16)));
        System.out.println("PASS routes, switches and cluster limits");

        long[] cost = {8,32,128,256,512,1024,2048,4096,8192,16384};
        int[] types = {63,63,63,63,127,127,127,255,255,255};
        for (int i=0;i<types.length;i++) {
            DiskPolicy d = DiskPolicy.tier(i);
            check(d.bytesPerType() == cost[i] && d.maxTypes() == types[i]);
            long max = (d.capacity() - cost[i]) * 8;
            check(d.used(1,max) == d.capacity() && d.used(1,max+1) > d.capacity());
            var ledger = new Ledger();
            UUID source=randomUUID(), target=randomUUID();
            Map<String,Long> full = new HashMap<>();
            for (int j=0;j<types[i];j++) full.put("item"+j,1L);
            ledger.register(target,d,full);
            ledger.register(source,d,Map.of("item0",1L,"extra",1L));
            expect(IllegalStateException.class, () ->
                ledger.reserve(new Move(randomUUID(),source,target,"extra",1)));
            check(ledger.available(source,"extra")==1);
            Move same = new Move(randomUUID(),source,target,"item0",1);
            ledger.reserve(same);
            ledger.finish(same.id(),true);
            check(ledger.balance(target,"item0")==2);
            expect(IllegalArgumentException.class, () -> d.used(d.maxTypes()+1, 10000));
        }
        var policy = DiskPolicy.tier(0);
        check(policy.used(63,63) == 512 && policy.used(1,8128) == 1024);
        expect(ArithmeticException.class, () -> new DiskPolicy(Long.MAX_VALUE,2,Long.MAX_VALUE).used(2,2));
        expect(IllegalArgumentException.class, () -> DiskPolicy.tier(10));
        check(DiskPolicy.baseCores(0)==1 && DiskPolicy.baseCores(9)==19683);
        check(DiskPolicy.tier(9).used(255,2114060288L)==268435456L);
        System.out.println("PASS 10 disk tiers, 256M cap, core progression and overflow");
        ProductionChecks.run();
        RecoveryChecks.run();

        Ledger l = new Ledger();
        UUID a=randomUUID(), b=randomUUID(), c=randomUUID();
        l.register(a, policy, Map.of("iron", 64L, "sword:A", 1L, "sword:B", 1L));
        l.register(b, policy, Map.of());
        l.register(c, new DiskPolicy(9,1,8), Map.of());
        expect(IllegalStateException.class, () -> l.register(a, policy, Map.of()));
        Move m = new Move(randomUUID(),a,c,"iron",8);
        check(l.reserve(m) == Status.RESERVED && l.reserve(m) == Status.RESERVED);
        check(l.available(a,"iron")==56 && l.balance(a,"iron")==64);
        expect(IllegalArgumentException.class, () -> l.reserve(new Move(m.id(),a,b,"iron",8)));
        expect(IllegalStateException.class, () -> l.reserve(new Move(randomUUID(),a,c,"iron",1)));
        expect(IllegalStateException.class, () -> l.reserve(new Move(randomUUID(),a,c,"sword:A",1)));
        check(l.finish(m.id(),false)==Status.CANCELLED && l.finish(m.id(),true)==Status.CANCELLED);
        check(l.available(a,"iron")==64 && l.balance(c,"iron")==0);
        System.out.println("PASS conflicting IDs, reserved destination space, cancellation");

        AtomicInteger won = new AtomicInteger();
        try (var pool=Executors.newFixedThreadPool(12)) {
            List<Callable<Void>> jobs=new ArrayList<>();
            for (int i=0;i<100;i++) jobs.add(() -> {
                var move=new Move(randomUUID(),a,b,"iron",64);
                try { l.reserve(move); }
                catch (IllegalStateException e) {
                    if (!"Insufficient stock".equals(e.getMessage())) throw e;
                    return null;
                }
                won.incrementAndGet();
                check(l.finish(move.id(),true)==Status.COMPLETED);
                return null;
            });
            for (var job:pool.invokeAll(jobs)) job.get();
        }
        check(won.get()==1 && l.balance(a,"iron")==0 && l.balance(b,"iron")==64);
        System.out.println("PASS 100 contending requests, exactly 1 winner");

        for(int i=0; i<10000; i++) {
            UUID from=i%2==0?a:b, to=from.equals(a)?b:a;
            Move x=new Move(randomUUID(),from,to,"sword:A",1);
            l.reserve(x);
            l.finish(x.id(),true);
            check(l.reserve(x)==Status.COMPLETED && l.finish(x.id(),true)==Status.COMPLETED);
            check(l.balance(to,"sword:A")==1 && l.balance(from,"sword:A")==0);
            check(l.balance(a,"sword:B")==1 && l.balance(b,"sword:B")==0);
        }
        System.out.println("PASS 10000 in-memory moves with replay, distinct variants");
    }
}
