package hz.performance.particle;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CollisionGateTest {
    @Test void onlyAnimatingParticlesSkipWhenEnabled() {
        assertFalse(CollisionGate.skipRaycast(false, false));
        assertFalse(CollisionGate.skipRaycast(false, true));
        assertFalse(CollisionGate.skipRaycast(true, false));
        assertTrue(CollisionGate.skipRaycast(true, true));
    }
    @Test void collisionCallbacksRemainEquivalentForStableState() {
        for (boolean anim : new boolean[]{false, true}) {
            for (boolean hit : new boolean[]{false, true}) {
                boolean old = hit && !anim;
                boolean updated = !CollisionGate.skipRaycast(true, anim) && hit && !anim;
                assertEquals(old, updated);
            }
        }
    }
}
