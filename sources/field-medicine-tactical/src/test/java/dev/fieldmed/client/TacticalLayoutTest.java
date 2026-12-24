package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TacticalLayoutTest {
    @Test void vanillaScaleNeverEnlarged() {
        assertEquals(1f,TacticalLayout.scale(800,600,246));
        float s=TacticalLayout.scale(320,180,246);
        assertTrue(s>0&&s<1);
        assertTrue(TacticalLayout.WIDTH*s<=312&&(246+TacticalLayout.HUD_SPACE)*s<=172);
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
            assertTrue(x>=TacticalLayout.STORAGE_X&&x+18<=TacticalLayout.INVENTORY_WIDTH&&y>=23&&y+18<=TacticalLayout.PANEL_BOTTOM);
            for(int j=0;j<i;j++){
                int xx=TacticalLayout.pocketX(j),yy=TacticalLayout.pocketY(group,j);
                assertTrue(x>=xx+18||xx>=x+18||y>=yy+18||yy>=y+18);
            }
        }
    }
    @Test void expandedInventoryFitsAndWeaponsAreLarger(){
        for(int[] size:new int[][]{{320,180},{550,309},{640,360},{800,600}}){
            int w=size[0],h=size[1];
            float s=TacticalLayout.scaleFor(w,h,TacticalLayout.INVENTORY_WIDTH,TacticalLayout.INVENTORY_HEIGHT);
            int x=TacticalLayout.leftFor(w,TacticalLayout.INVENTORY_WIDTH,s),y=TacticalLayout.top(h,TacticalLayout.INVENTORY_HEIGHT,s);
            assertTrue(x>=0&&x+TacticalLayout.INVENTORY_WIDTH*s<=w);
            assertTrue(TacticalLayout.hudY(h,y,s)>=TacticalLayout.PANEL_BOTTOM+5);
        }
        assertTrue(TacticalLayout.RIFLE_WIDTH>102&&TacticalLayout.RIFLE_HEIGHT>25);
        assertTrue(TacticalLayout.RIFLE_TOP+TacticalLayout.RIFLE_HEIGHT<TacticalLayout.RIFLE_BOTTOM);
        assertTrue(TacticalLayout.RIFLE_BOTTOM+TacticalLayout.RIFLE_HEIGHT<=TacticalLayout.PANEL_BOTTOM);
        assertTrue(TacticalLayout.RIFLE_X+TacticalLayout.RIFLE_WIDTH<TacticalLayout.PISTOL_X);
        assertTrue(TacticalLayout.PISTOL_X+TacticalLayout.PISTOL_SIZE<TacticalLayout.GEAR_PANEL_WIDTH);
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
                assertEquals(TacticalLayout.tabX(i,0),x);
                assertEquals(TacticalLayout.tabWidth(i,0),w);
                assertEquals(i,TacticalLayout.tabAt(x,0,selected));
                assertEquals(i,TacticalLayout.tabAt(x+w-1,19,selected));
                assertEquals(-1,TacticalLayout.tabAt(x+w,19,selected));
            }
        }
        assertEquals(-1,TacticalLayout.tabAt(0,20,0));
    }
    @Test void allTabsShareSameFrame(){
        assertEquals(TacticalLayout.WIDTH,TacticalLayout.INVENTORY_WIDTH);
        assertEquals(TacticalLayout.HEIGHT,TacticalLayout.INVENTORY_HEIGHT);
        assertEquals(TacticalLayout.HEIGHT,TacticalLayout.EXPANDED_HEIGHT);
        assertTrue(TacticalLayout.tabX(4,4)+TacticalLayout.tabWidth(4,4)<TacticalLayout.WIDTH-18);
        for(int[] wh:new int[][]{{320,180},{550,309},{800,600}}){
            float scale=TacticalLayout.scale(wh[0],wh[1],TacticalLayout.HEIGHT);
            assertEquals(scale,TacticalLayout.scaleFor(wh[0],wh[1],TacticalLayout.INVENTORY_WIDTH,TacticalLayout.INVENTORY_HEIGHT));
            assertEquals(TacticalLayout.left(wh[0],scale),TacticalLayout.leftFor(wh[0],TacticalLayout.INVENTORY_WIDTH,scale));
        }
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
