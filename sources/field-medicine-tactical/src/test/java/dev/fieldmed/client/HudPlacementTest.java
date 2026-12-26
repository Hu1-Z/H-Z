package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HudPlacementTest {
    @Test void worldHudDoesNotOverlapTaCZOrLeaveScreen(){
        for(int[] wh:new int[][]{{320,180},{550,309},{610,343},{640,360},{800,600},{1920,1080}}){
            for(boolean leftHanded:new boolean[]{false,true}){
                var p=HudPlacement.world(wh[0],wh[1],leftHanded);
                assertTrue(p.x()>=0&&p.x()+110*p.scale()<=wh[0]+.01f);
                assertTrue(p.y()>=0&&p.y()+19*p.scale()<=wh[1]);
                if(p.y()+19*p.scale()>wh[1]-44){
                    assertTrue(p.x()>=wh[0]/2+96+(leftHanded?30:0));
                    assertTrue(p.x()+110*p.scale()<=wh[0]-122+.01f);
                }
            }
        }
    }
    @Test void wideGuiSitsNextToHotbarAtBottom(){
        var p=HudPlacement.world(640,360,false);
        assertEquals(416f,p.x());
        assertEquals(102f/110f,p.scale(),.0001f);
        assertEquals(357f-18f*p.scale(),p.y(),.0001f);
        assertEquals(292f,HudPlacement.world(550,360,false).y());
    }
    @Test void inventoryFitsBesideScaledHotbar(){
        for(int[] wh:new int[][]{{320,180},{320,240},{400,260},{550,309},{640,360}}){
            float kit=TacticalLayout.scale(wh[0],wh[1],TacticalLayout.HEIGHT);
            var p=HudPlacement.inventory(wh[0],wh[1],kit);
            assertTrue(p.scale()>0&&p.scale()<=1);
            assertTrue(p.x()>=wh[0]/2f+92*kit+4);
            assertTrue(p.x()+110*p.scale()<=wh[0]+.01f);
            assertTrue(p.y()+18*p.scale()<=wh[1]);
        }
    }
}
