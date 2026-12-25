package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HudPlacementTest {
    @Test void worldHudDoesNotOverlapTaCZOrLeaveScreen(){
        for(int[] wh:new int[][]{{320,180},{550,309},{640,360},{800,600}}){
            int x=HudPlacement.x(wh[0]),y=HudPlacement.y(wh[0],wh[1]);
            assertTrue(x>=0&&x+98<=wh[0]);
            assertTrue(y>=0&&y+19<wh[1]-44);
        }
    }
    @Test void inventoryFitsBesideScaledHotbar(){
        assertEquals(1f,HudPlacement.inventoryScale(640,1f));
        assertEquals(292,HudPlacement.y(640,360));
        for(int[] wh:new int[][]{{320,180},{320,240},{400,260},{550,309},{640,360}}){
            float kit=TacticalLayout.scale(wh[0],wh[1],TacticalLayout.HEIGHT);
            float gauge=HudPlacement.inventoryScale(wh[0],kit);
            assertTrue(gauge>0&&gauge<=1);
            assertTrue(105*gauge+92*kit+8<=wh[0]/2f+.01f);
        }
    }
}
