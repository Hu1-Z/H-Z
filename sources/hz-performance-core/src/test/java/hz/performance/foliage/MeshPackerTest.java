package hz.performance.foliage;

import java.nio.ByteBuffer;
import java.util.Random;
import hz.performance.thread.ThreadEngine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MeshPackerTest {
    @Test void exactAcrossFormatsAndMutations() {
        try (ThreadEngine pool = new ThreadEngine(2,4)) {
            MeshPacker p = new MeshPacker(1<<20,2,pool);
            Random rng = new Random(4800);
            for (int i=0;i<200;i++) {
                int n=1+rng.nextInt(2048), w= new int[]{32,40,48,52,56,61,64}[i%7];
                ByteBuffer v=ByteBuffer.allocateDirect(n*w+5), a=ByteBuffer.allocateDirect(n*8);
                byte[] data=new byte[v.capacity()];
                rng.nextBytes(data);
                v.put(0,data).position(5);
                byte[] weights=new byte[a.capacity()];
                rng.nextBytes(weights);
                a.put(0,weights);
                ByteBuffer dest=ByteBuffer.allocateDirect(n*(w+8));
                for (int pass=0;pass<5;pass++) {
                    if(pass==3) v.put(5,(byte)(v.get(5)^1));
                    if(pass==4) a.put(a.limit()-1,(byte)(a.get(a.limit()-1)^1));
                    ByteBuffer ref=ByteBuffer.allocate(dest.capacity());
                    for(int j=0;j<n;j++){
                        ref.put(j*(w+8),v,5+j*w,w);
                        ref.put(j*(w+8)+w,a,j*8,8);
                    }
                    dest.put(0,(byte)(ref.get(0)^1));
                    assertTrue(p.pack(i,dest,v,5,w,a));
                    assertEquals(-1,ref.mismatch(dest));
                    assertEquals(5,v.position());
                    assertEquals(0,a.position());
                    assertTrue(p.bytes() <= (1<<20));
                }
            }
        }
    }
    @Test void rejectedWorkerAndBadFormats() {
        ThreadEngine pool=new ThreadEngine(1,1);
        pool.close();
        MeshPacker p=new MeshPacker(0,1,pool);
        ByteBuffer v=ByteBuffer.allocate(64), a=ByteBuffer.allocate(16), dst=ByteBuffer.allocate(80);
        v.put(32,(byte)13);
        assertFalse(p.pack(1,dst,v,0,31,a));
        assertTrue(p.pack(1,dst,v,0,32,a));
        assertEquals(13,dst.get(40));
        assertEquals(0,p.bytes());
    }
    @Test void exactCurveKey() {
        CurveCache c=new CurveCache();
        c.put(+0f,2,false,12f);
        assertEquals(12f,c.lookup(+0f,2,false));
        assertTrue(Float.isNaN(c.lookup(-0f,2,false)));
        assertTrue(Float.isNaN(c.lookup(+0f,2,true)));
        assertTrue(Float.isNaN(c.lookup(+0f,3,false)));
    }
}
