package hz.performance.foliage;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class SectionLightingCacheTest {
    @Test void scopeAndIdentity() {
        Object world = new Object(), otherWorld = new Object(), state = new Object(), otherState = new Object();
        AtomicInteger calls = new AtomicInteger();
        assertNull(SectionLightingCache.current());
        SectionLightingCache.during(() -> {
            var c = SectionLightingCache.current();
            assertNotNull(c);
            assertEquals(1,c.light(world,state,1,calls::incrementAndGet));
            assertEquals(1,c.light(world,state,1,calls::incrementAndGet));
            assertEquals(2,c.light(world,otherState,1,calls::incrementAndGet));
            assertEquals(3,c.light(otherWorld,state,1,calls::incrementAndGet));
            assertEquals(4,c.light(world,state,2,calls::incrementAndGet));
            assertEquals(0.5f,c.shade(world,state,1,() -> 0.5f));
            assertEquals(0.5f,c.shade(world,state,1,() -> 0.7f));
        });
        assertNull(SectionLightingCache.current());
        SectionLightingCache.during(() -> assertEquals(5,SectionLightingCache.current().light(world,state,1,calls::incrementAndGet)));
    }
    @Test void cleanupAfterFailure() {
        assertThrows(IllegalStateException.class, () -> SectionLightingCache.during(() -> { throw new IllegalStateException(); }));
        assertNull(SectionLightingCache.current());
    }
    @Test void nestedRebuildAndExceptionalExit() {
        Object world = new Object(), state = new Object();
        SectionLightingCache.during(() -> {
            var cache = SectionLightingCache.current();
            assertEquals(5,cache.light(world,state,0,()->5));
            SectionLightingCache.during(() -> {
                assertNull(SectionLightingCache.current());
                SectionLightingCache.during(() -> assertNull(SectionLightingCache.current()));
            });
            assertEquals(5,cache.light(world,state,0,()->6));
        });
        assertThrows(IllegalStateException.class, () -> SectionLightingCache.during(() -> {
            assertEquals(7,SectionLightingCache.current().light(world,state,0,()->7));
            throw new IllegalStateException();
        }));
        SectionLightingCache.during(() -> assertEquals(9,SectionLightingCache.current().light(world,state,0,()->9)));
    }
    @Test void boundedCacheFallsBack() {
        Object w = new Object(), s = new Object();
        SectionLightingCache.during(() -> {
            var c = SectionLightingCache.current();
            for (int i=0;i<4096;i++) {
                int value = i;
                assertEquals(value,c.light(w,s,i,()->value));
            }
            assertEquals(11,c.light(w,s,4096,()->11));
            assertEquals(12,c.light(w,s,4096,()->12));
            assertEquals(0,c.light(w,s,0,()->-1)); 
        });
    }
}
