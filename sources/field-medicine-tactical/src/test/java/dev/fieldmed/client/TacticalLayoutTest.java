package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TacticalLayoutTest {
    @Test void vanillaScaleNeverEnlarged() {
        assertEquals(1f,TacticalLayout.scale(800,600,246));
        float s=TacticalLayout.scale(320,180,246);
        assertTrue(s>0&&s<1);
        assertTrue(324*s<=312&&246*s<=172);
    }
    @Test void originalPocketIndicesReversedVisuallyOnly() {
        assertEquals(27,TacticalLayout.pocketIndex(0,0));
        assertEquals(18,TacticalLayout.pocketIndex(1,0));
        assertEquals(9,TacticalLayout.pocketIndex(2,0));
        assertEquals(35,TacticalLayout.pocketIndex(0,8));
    }
    @Test void wheelHitAndDeadZone() {
        assertEquals(-1,TacticalLayout.sector(0,0,3,45));
        assertEquals(-1,TacticalLayout.sector(46,0,3,45));
        assertEquals(0,TacticalLayout.sector(25,-25,3,45));
        assertEquals(1,TacticalLayout.sector(0,25,3,45));
        assertEquals(2,TacticalLayout.sector(-25,-25,3,45));
        assertTrue(TacticalLayout.moved(3,0,0,0));
        assertFalse(TacticalLayout.moved(1,1,0,0));
    }
    @Test void tabBounds() {
        assertEquals(4,TacticalLayout.tabAt(109,19));
        assertEquals(-1,TacticalLayout.tabAt(110,19));
        assertEquals(-1,TacticalLayout.tabAt(0,20));
    }
}
