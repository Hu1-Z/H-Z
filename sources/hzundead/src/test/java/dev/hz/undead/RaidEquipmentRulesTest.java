package dev.hz.undead;
public final class RaidEquipmentRulesTest {
    private static void assertTrue(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args) {
        var c4=RaidEquipmentRules.Charge.C4;var large=RaidEquipmentRules.Charge.HEAVY;
        assertTrue(c4.setupTicks==20&&c4.fuseTicks==100&&large.setupTicks==200&&large.fuseTicks==200);
        for(var c:RaidEquipmentRules.Charge.values()){
            int flashes=0;
            assertTrue(!c.screenFlash(-1)&&!c.screenFlash(c.fuseTicks));
            for(int t=0;t<c.fuseTicks;t++){
                assertTrue(c.screenFlash(t)==(t%20<6));
                if(c.screenFlash(t)&&(t==0||!c.screenFlash(t-1)))flashes++;
            }
            assertTrue(flashes==c.fuseTicks/20);
            int count=0;
            for(int x=-5;x<=5;x++)for(int y=-5;y<=5;y++)for(int z=-5;z<=5;z++)
                if(c.contains(x,y,z))count++;
            assertTrue(count==c.cubeSide*c.cubeSide*c.cubeSide);
        }
        var home=RaidEquipmentRules.Bag.HOME;var raider=RaidEquipmentRules.Bag.RAIDER;
        assertTrue(RaidEquipmentRules.BAG_HP==50);
        assertTrue(home.placementAllowed(true,false)&&!home.placementAllowed(false,false));
        assertTrue(raider.placementAllowed(false,false)&&!raider.placementAllowed(false,true));
        assertTrue(home.respawnDelay(false)==0&&home.respawnDelay(true)==2400&&raider.respawnDelay(false)==2400);
        assertTrue(!raider.respawnAllowed(true,false,false,false,0));
        assertTrue(raider.respawnAllowed(true,false,false,true,0)&&raider.respawnAllowed(true,false,false,true,1));
        assertTrue(!raider.respawnAllowed(true,false,false,true,2)&&!raider.respawnAllowed(false,false,false,true,0));
        assertTrue(home.respawnAllowed(true,true,false,false,1000)&&!home.respawnAllowed(true,false,false,false,0));
        System.out.println("Raid equipment rules: timing, cubic bounds, placement, respawn delay and use limit passed");
    }
}
