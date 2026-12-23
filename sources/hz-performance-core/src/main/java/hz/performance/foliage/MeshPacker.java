package hz.performance.foliage;

import hz.performance.Metrics;
import hz.performance.thread.ThreadEngine;
import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * Only the two flat streams at the end of MC2 meshSection are processed here.
 * No GL, level, sprite, model or Iris state escapes the render thread.
 * Source and destination owners stay alive until the synchronous join.
 */
public final class MeshPacker {
    private static final boolean PARALLEL = Boolean.parseBoolean(System.getProperty("hz.foliage.parallel", "true"));
    private static final int LIMIT = Math.clamp(Integer.getInteger("hz.foliage.cacheMiB",16),0,128) << 20;
    private static final int THRESHOLD = Math.clamp(Integer.getInteger("hz.foliage.minVertices",32768),512,65536);
    private static final ThreadLocal<MeshPacker> LOCAL =
        ThreadLocal.withInitial(() -> new MeshPacker(LIMIT, THRESHOLD, ThreadEngine.shared()));
    public static MeshPacker current() { return LOCAL.get(); }

    // Render-thread confined. Reuse depends on byte equality, never on a section ID alone.
    private record Entry(int width, byte[] vertices, byte[] weights, byte[] packed) {
        int bytes() { return packed.length * 2; }
        boolean matches(int w, ByteBuffer v, ByteBuffer a) {
            return width == w && v.remaining() == vertices.length && a.remaining() == weights.length
                && v.mismatch(ByteBuffer.wrap(vertices)) == -1 && a.mismatch(ByteBuffer.wrap(weights)) == -1;
        }
    }
    private final LinkedHashMap<Long,Entry> cache = new LinkedHashMap<>(64,.75f,true);
    private final int limit, threshold;
    private final ThreadEngine pool;
    // A cold flight over many distinct sections must not allocate a mesh per miss.
    // These samples control admission only. A hit always compares all bytes above.
    private final long[] keys = new long[2048], samples = new long[2048];
    private final int[] sizes = new int[2048];
    private boolean repeated(long key, int size, ByteBuffer v, ByteBuffer w) {
        long mixed = key * 0x9E3779B97F4A7C15L;
        int i = (int)((mixed ^ (mixed >>> 32)) & 2047);
        long sample = w.getLong(0) ^ Long.rotateLeft(w.getLong(w.limit()-8),19);
        if (v.remaining() >= 8) sample ^= v.getLong(v.position()) ^ Long.rotateLeft(v.getLong(v.limit()-8),11);
        boolean repeat = sizes[i] == size && keys[i] == key && samples[i] == sample;
        keys[i] = key;
        samples[i] = sample;
        sizes[i] = repeat ? 0 : size;
        return repeat;
    }
    private int used;
    public MeshPacker(int limit, int threshold, ThreadEngine pool) {
        this.limit = limit;
        this.threshold = threshold;
        this.pool = pool;
    }
    int bytes() { return used; }
    public boolean pack(long key, ByteBuffer dst, ByteBuffer vertices, int base, int width, ByteBuffer weights) {
        if (width <= 0 || width > 1024 || base != vertices.position() || weights.position() != 0
            || weights.remaining() % 8 != 0 || dst.isReadOnly() || dst.position() != 0) return false;
        int n = weights.remaining() / 8;
        if (n == 0 || (long)n * width != vertices.remaining() || (long)n * (width + 8) != dst.limit()) return false;
        long start = Metrics.ON ? System.nanoTime() : 0;
        Metrics.VERTICES.add(n);
        try {
            int size = dst.limit();
            boolean eligible = limit > 0 && size <= limit / 4;
            if (eligible) {
                Entry old = cache.get(key);
                if (old != null && old.matches(width,vertices,weights)) {
                    dst.put(0,old.packed);
                    Metrics.MESH_HIT.inc();
                    return true;
                }
                Metrics.MESH_MISS.inc();
                if (old != null) { used -= old.bytes(); cache.remove(key); }
                eligible = repeated(key,size,vertices,weights);
            }
            if (eligible) {
                while (used + 2 * size > limit || cache.size() >= 512) {
                    used -= cache.pollFirstEntry().getValue().bytes();
                    Metrics.EVICTIONS.inc();
                }
            }
            if (!PARALLEL || n < threshold || pool.busy() || !split(dst,vertices,weights,width,n))
                copy(dst,vertices,weights,width,0,n);
            if (eligible) {
                byte[] v = new byte[vertices.remaining()], a = new byte[weights.remaining()], out = new byte[size];
                vertices.get(base,v);
                weights.get(0,a);
                dst.get(0,out);
                Entry entry = new Entry(width,v,a,out);
                cache.put(key,entry);
                used += entry.bytes();
            }
            return true;
        } finally {
            if (Metrics.ON) Metrics.PACK_NS.add(System.nanoTime()-start);
        }
    }
    private boolean split(ByteBuffer d, ByteBuffer v, ByteBuffer a, int w, int n) {
        int mid = n / 2;
        // Independent views, disjoint write ranges. Never cancel a running native-buffer access.
        ByteBuffer dest = d.duplicate(), verts = v.asReadOnlyBuffer(), attrs = a.asReadOnlyBuffer();
        FutureTask<Void> task = new FutureTask<>(() -> { copy(dest,verts,attrs,w,mid,n); return null; });
        if (!pool.submit(task)) return false;
        try {
            copy(d,v,a,w,0,mid);
        } finally {
            // If queued behind other work, claim it locally. FutureTask guarantees one execution.
            task.run();
            boolean interrupted = false;
            try {
                for (;;) {
                    try { task.get(); break; }
                    catch (InterruptedException ex) { interrupted = true; }
                    catch (ExecutionException ex) {
                        if (ex.getCause() instanceof Error error) throw error;
                        copy(d,v,a,w,mid,n);
                        break;
                    }
                }
            } finally { if (interrupted) Thread.currentThread().interrupt(); }
        }
        Metrics.PARALLEL.inc();
        return true;
    }
    private static void copy(ByteBuffer d, ByteBuffer v, ByteBuffer a, int width, int from, int to) {
        int stride = width + 8;
        // Preserve byte order even when the vertex stream and LWJGL allocation disagree.
        // Set the order on private views, never on a game-owned buffer.
        if (width % 4 == 0) {
            ByteBuffer verts = v.duplicate().order(java.nio.ByteOrder.nativeOrder());
            ByteBuffer attrs = a.duplicate().order(java.nio.ByteOrder.nativeOrder());
            ByteBuffer dest = d.duplicate().order(java.nio.ByteOrder.nativeOrder());
            int aligned = width & ~7;
            for (int i=from; i<to; i++) {
                int src = v.position() + i*width, off = i*stride;
                for (int k=0; k<aligned; k+=8) dest.putLong(off+k, verts.getLong(src+k));
                if (aligned != width) dest.putInt(off+aligned,verts.getInt(src+aligned));
                dest.putLong(off+width,attrs.getLong(i*8));
            }
            return;
        }
        for (int i=from; i<to; i++) {
            d.put(i*stride,v,v.position()+i*width,width);
            d.put(i*stride+width,a,i*8,8);
        }
    }
}
