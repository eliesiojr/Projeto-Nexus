package dev.nexusstorage.core;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.CRC32C;
import static java.nio.file.StandardOpenOption.*;

/**
 * Synchronous prototype for internal transfers only. Keep off the game thread.
 * A complete, checksummed record is the replay unit. No recovery by guessing.
 */
public final class TransferJournal implements AutoCloseable {
    private static final int MAGIC = 0x4E580001;
    private static final int MAX_FRAME = 4 * 1024 * 1024;
    public record Seed(int level, Map<String,Long> items) {
        public Seed { items = Map.copyOf(items); }
    }
    private final FileChannel file;
    private final Ledger ledger = new Ledger();
    private long sequence;

    private TransferJournal(Path path, Map<UUID,Seed> initial) throws IOException {
        file = initial == null ? FileChannel.open(path, READ, WRITE)
                               : FileChannel.open(path, CREATE_NEW, READ, WRITE);
        try {
            if (file.tryLock() == null) throw new IOException("Journal in use");
            if (initial == null) {
                restore();
            } else {
                if (initial.isEmpty()) throw new IllegalArgumentException("No disks");
                var buffer = new ByteArrayOutputStream();
                var out = new DataOutputStream(buffer);
                out.writeInt(initial.size());
                for (var entry:initial.entrySet()) {
                    var seed = entry.getValue();
                    ledger.register(entry.getKey(), DiskPolicy.tier(seed.level), seed.items);
                    writeId(out,entry.getKey());
                    out.writeInt(seed.level);
                    out.writeInt(seed.items.size());
                    for (var item:seed.items.entrySet()) {
                        out.writeUTF(item.getKey());
                        out.writeLong(item.getValue());
                    }
                }
                append(buffer.toByteArray());
            }
        } catch (IOException | RuntimeException e) {
            file.close();
            throw e;
        }
    }

    public static TransferJournal create(Path path, Map<UUID,Seed> initial) throws IOException {
        return new TransferJournal(path,Map.copyOf(initial));
    }
    public static TransferJournal open(Path path) throws IOException {
        return new TransferJournal(path,null);
    }

    private static void writeId(DataOutputStream out, UUID value) throws IOException {
        out.writeLong(value.getMostSignificantBits());
        out.writeLong(value.getLeastSignificantBits());
    }
    private static UUID readId(DataInputStream in) throws IOException {
        return new UUID(in.readLong(), in.readLong());
    }

    private void append(byte[] payload) throws IOException {
        if (payload.length > MAX_FRAME) throw new IOException("Record too large");
        var frame = ByteBuffer.allocate(20+payload.length);
        frame.putInt(MAGIC).putLong(sequence).putInt(payload.length).put(payload);
        var crc = new CRC32C();
        crc.update(frame.array(),0,frame.position());
        frame.putInt((int)crc.getValue()).flip();
        while (frame.hasRemaining()) file.write(frame);
        file.force(true);
        sequence++;
    }

    private ByteBuffer read(int size) throws IOException {
        var buffer = ByteBuffer.allocate(size);
        while (buffer.hasRemaining())
            if (file.read(buffer)<0) throw new EOFException("Incomplete record " + sequence);
        return buffer.flip();
    }

    private void restore() throws IOException {
        do {
            var header = read(16);
            if (header.getInt()!=MAGIC || header.getLong()!=sequence)
                throw new IOException("Invalid journal version or sequence");
            int length = header.getInt();
            if (length<1 || length>MAX_FRAME) throw new IOException("Invalid length");
            var payload = read(length).array();
            var crc = new CRC32C();
            crc.update(header.array());
            crc.update(payload);
            if (read(4).getInt()!=(int)crc.getValue()) throw new IOException("Checksum mismatch");
            var in = new DataInputStream(new ByteArrayInputStream(payload));
            if (sequence==0) {
                int count = in.readInt();
                if (count<1) throw new IOException("Missing disk table");
                for (int i=0;i<count;i++) {
                    var uuid = readId(in);
                    var policy = DiskPolicy.tier(in.readInt());
                    int types=in.readInt();
                    if (types<0 || types>policy.maxTypes()) throw new IOException("Invalid type count");
                    var stock=new HashMap<String,Long>();
                    for(int j=0;j<types;j++)
                        if (stock.put(in.readUTF(),in.readLong())!=null) throw new IOException("Duplicate variant");
                    ledger.register(uuid,policy,stock);
                }
            } else {
                var m = new Ledger.Move(readId(in),readId(in),readId(in),in.readUTF(),in.readLong());
                if (ledger.reserve(m)!=Ledger.Status.RESERVED) throw new IOException("Duplicate record");
                ledger.finish(m.id(),true);
            }
            if (in.available()!=0) throw new IOException("Unexpected trailing bytes");
            sequence++;
        } while (file.position()<file.size());
    }

    public synchronized long balance(UUID disk, String variant) {
        if (!file.isOpen()) throw new IllegalStateException("Closed journal");
        return ledger.balance(disk,variant);
    }

    public synchronized Ledger.Status transfer(Ledger.Move m) throws IOException {
        return transfer(m,()->{},()->{});
    }

    // Package-private fault injection points for the separate JVM recovery tests.
    synchronized Ledger.Status transfer(Ledger.Move m, Runnable beforeWrite, Runnable afterForce) throws IOException {
        if (!file.isOpen()) throw new IOException("Closed journal");
        var status=ledger.reserve(m);
        if (status!=Ledger.Status.RESERVED) return status;
        try {
            var bytes=new ByteArrayOutputStream();
            var out=new DataOutputStream(bytes);
            writeId(out,m.id());
            writeId(out,m.source());
            writeId(out,m.target());
            out.writeUTF(m.variant());
            out.writeLong(m.units());
            beforeWrite.run();
            append(bytes.toByteArray());
            afterForce.run();
            return ledger.finish(m.id(),true);
        } catch (IOException | RuntimeException e) {
            // A failed write may still have reached storage. Reopen before any further action.
            file.close();
            throw e;
        }
    }

    @Override public synchronized void close() throws IOException { file.close(); }
}
