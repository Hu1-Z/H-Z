package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HudPlacementTest {
    @Test void worldHudDoesNotOverlapTaCZOrLeaveScreen(){
        for(int[] wh:new int[][]{{320,180},{550,309},{640,360},{800,600}}){
            int x=HudPlacement.x(wh[0]),y=HudPlacement.y(wh[0],wh[1],false);
            assertTrue(x>=0&&x+98<=wh[0]);
            assertTrue(y>=0&&y+19<wh[1]-44);
        }
    }
    @Test void inventoryAtBottomOutsideNormalFrame(){
        assertEquals(337,HudPlacement.y(640,360,true));
        assertEquals(292,HudPlacement.y(640,360,false));
    }
}
