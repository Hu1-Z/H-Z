package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TacticalLayoutTest {
    @Test void vanillaScaleNeverEnlarged() {
        assertEquals(1f,TacticalLayout.scale(800,600,246));
        float s=TacticalLayout.scale(320,180,246);
        assertTrue(s>0&&s<1);
        assertTrue(324*s<=312&&(246+TacticalLayout.HUD_SPACE)*s<=172);
    }
    @Test void originalPocketIndicesReversedVisuallyOnly() {
        assertEquals(27,TacticalLayout.pocketIndex(0,0));
        assertEquals(18,TacticalLayout.pocketIndex(1,0));
        assertEquals(9,TacticalLayout.pocketIndex(2,0));
        assertEquals(35,TacticalLayout.pocketIndex(0,8));
    }
    @Test void pocketsFitWithoutOverlap(){
        for(int group=0;group<3;group++)for(int i=0;i<9;i++){
            int x=TacticalLayout.pocketX(i),y=TacticalLayout.pocketY(group,i);
            assertTrue(x>=162&&x+18<=324&&y>=23&&y+18<=248);
            for(int j=0;j<i;j++){
                int xx=TacticalLayout.pocketX(j),yy=TacticalLayout.pocketY(group,j);
                assertTrue(x>=xx+18||xx>=x+18||y>=yy+18||yy>=y+18);
            }
        }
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
        for(int selected=0;selected<5;selected++){
            for(int i=0;i<5;i++){
                int x=TacticalLayout.tabX(i,selected),w=TacticalLayout.tabWidth(i,selected);
                assertEquals(i,TacticalLayout.tabAt(x,0,selected));
                assertEquals(i,TacticalLayout.tabAt(x+w-1,19,selected));
                assertEquals(-1,TacticalLayout.tabAt(x+w,19,selected));
            }
        }
        assertEquals(-1,TacticalLayout.tabAt(0,20,0));
    }
    @Test void hudHasGapAndStaysOnScreen(){
        for(int h:new int[]{180,266,600}){
            float s=TacticalLayout.scale(360,h,TacticalLayout.HEIGHT);
            int top=TacticalLayout.top(h,TacticalLayout.HEIGHT,s);
            int y=TacticalLayout.hudY(h,top,s);
            assertTrue(y>=TacticalLayout.HEIGHT+5);
            assertTrue(top+(y+18)*s<=h);
        }
    }
    @Test void wheelsOnlyForThreeEquipmentSlots(){
        for(int i=0;i<187;i++)assertEquals(i==5||i==6||i==181,TacticalLayout.wheelSlot(i));
    }
}
