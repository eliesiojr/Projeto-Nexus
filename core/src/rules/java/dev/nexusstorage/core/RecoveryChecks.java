package dev.nexusstorage.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

public final class RecoveryChecks {
    private static final String KEY="minecraft:diamond";
    private static final UUID A=new UUID(0,1), B=new UUID(0,2);
    private static final Ledger.Move MOVE=new Ledger.Move(new UUID(0,3),A,B,KEY,1000);
    private static void check(boolean ok) { if(!ok) throw new AssertionError(); }

    public static void main(String[] args) throws Exception {
        try(var journal=TransferJournal.open(Path.of(args[0]))) {
            journal.transfer(MOVE,
                ()->{ if(args[1].equals("before")) Runtime.getRuntime().halt(31); },
                ()->{ if(args[1].equals("after")) Runtime.getRuntime().halt(32); });
            throw new AssertionError("Fault injection missed");
        }
    }

    static void run() throws Exception {
        Path root=Files.createDirectories(Path.of("build","recovery-tests"));
        Path dir=Files.createTempDirectory(root,"case-");
        for (String stage:List.of("before","after")) {
            Path path=dir.resolve(stage+".nx");
            try(var journal=TransferJournal.create(path,Map.of(
                    A,new TransferJournal.Seed(0,Map.of(KEY,1200L)),
                    B,new TransferJournal.Seed(0,Map.of(KEY,50L))))) {
                check(journal.balance(A,KEY)==1200);
            }
            var child=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                "-cp",System.getProperty("java.class.path"),RecoveryChecks.class.getName(),
                path.toAbsolutePath().toString(),stage).inheritIO().start();
            if(!child.waitFor(30,TimeUnit.SECONDS)) {
                child.destroyForcibly();
                throw new AssertionError("Recovery child timed out");
            }
            boolean before=stage.equals("before");
            check(child.exitValue()==(before?31:32));
            try(var journal=TransferJournal.open(path)) {
                long a=journal.balance(A,KEY), b=journal.balance(B,KEY);
                check(a==(before?1200:200) && b==(before?50:1050) && a+b==1250);
                System.out.println("PASS JVM halt "+stage+" commit: A="+a+" B="+b);
                journal.transfer(MOVE);
                journal.transfer(MOVE);
                check(journal.balance(A,KEY)==200 && journal.balance(B,KEY)==1050);
            }
            try(var journal=TransferJournal.open(path)) {
                check(journal.balance(A,KEY)==200 && journal.balance(B,KEY)==1050);
            }
            byte[] valid=Files.readAllBytes(path);
            for (String fault:List.of("tail","checksum","version")) {
                byte[] bytes=Arrays.copyOf(valid,valid.length-(fault.equals("tail")?1:0));
                if (!fault.equals("tail")) bytes[fault.equals("version")?3:bytes.length-1]^=1;
                Path invalid=Files.write(dir.resolve(stage+"-"+fault+".nx"),bytes);
                try(var ignored=TransferJournal.open(invalid)) {
                    throw new AssertionError("Damaged journal accepted");
                } catch(IOException expected) {
                    check(Arrays.equals(bytes,Files.readAllBytes(invalid)));
                }
            }
        }
        System.out.println("PASS replay, version, truncated tail and checksum, originals preserved");
    }
}
