package hz.performance.animation;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import hz.performance.thread.ThreadEngine;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class SquadCacheTest {
    private static SquadCache.Key key(float x) {
        return SquadCache.Key.of(new Quaternionf(x,0,0,1),new Quaternionf(),new Quaternionf());
    }
    @Test void bitExactAndIndependentCopies() {
        SquadCache c = new SquadCache(2);
        float[] value={1,2,3,4};
        c.put(key(0f),value);
        value[0]=99;
        assertNull(c.get(key(-0f)));
        assertNull(c.get(key(0.001f)));
        float[] read=c.get(key(0f));
        assertArrayEquals(new float[]{1,2,3,4},read);
        read[1]=99;
        assertEquals(2,c.get(key(0f))[1]);
    }
    @Test void boundedCacheAndNoOverwrite() {
        SquadCache c=new SquadCache(1);
        c.put(key(0),new float[]{1,2,3,4});
        c.put(key(0),new float[]{5,6,7,8});
        c.put(key(1),new float[]{9,9,9,9});
        assertEquals(1,c.size());
        assertNull(c.get(key(1)));
        assertEquals(1,c.get(key(0))[0]);
    }
    @Test void workerPublishesOwnedResult() throws Exception {
        SquadCache c=new SquadCache(4);
        CountDownLatch done=new CountDownLatch(1);
        try(ThreadEngine engine=new ThreadEngine(1,2)) {
            assertTrue(engine.submit(()->{c.put(key(2),new float[]{1,2,3,4});done.countDown();}));
            assertTrue(done.await(5,TimeUnit.SECONDS));
            assertArrayEquals(new float[]{1,2,3,4},c.get(key(2)));
        }
    }
}
