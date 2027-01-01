package dev.fieldmed;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StaminaRulesTest {
    @Test void cadenceRecoversAndHeartbeats(){
        var c=new StaminaCadence();
        assertTrue(c.refreshLoad(false));
        assertTrue(c.shouldSend(false,false));
        c.loaded();c.sent();
        assertFalse(c.refreshLoad(true));
        for(int i=1;i<=19;i++){
            // Entity age is deliberately irrelevant to this clock.
            c.tick();
            assertEquals(i>=2,c.refreshLoad(true));
            assertEquals(i>=4,c.shouldSend(true,false));
            assertFalse(c.shouldSend(false,false));
            assertTrue(c.shouldSend(false,true));
        }
        c.tick();
        assertTrue(c.refreshLoad(false));
        assertTrue(c.shouldSend(false,false));
        c.sent();c.loaded();
        assertFalse(c.shouldSend(false,false));
        c.resync();
        assertTrue(c.shouldSend(false,false));
        assertTrue(c.refreshLoad(false));
    }
    @Test void invalidSavedValueIsRecovered(){
        assertEquals(100,StaminaRules.validEnergy(Double.NaN));
        assertEquals(100,StaminaRules.validEnergy(Double.POSITIVE_INFINITY));
        assertEquals(0,StaminaRules.validEnergy(-1));
        assertEquals(50,StaminaRules.validEnergy(50));
    }
    @Test void onlyRealBackpackSlot(){
        assertTrue(BackpackSlotPolicy.allows(true,"backpack"));
        assertFalse(BackpackSlotPolicy.allows(true,"back"));
        assertFalse(BackpackSlotPolicy.allows(true,"belt"));
        assertTrue(BackpackSlotPolicy.allows(false,"back"));
    }
    @Test void gearClasses(){
        for(String id:new String[]{"beta7_shoulderpads","beta7_shoulderpads_ash","beta7_shoulderpads_slate",
                "insurgency_commander_shoulderpads","nato_shoulderpads","nato_shoulderpads_woodland",
                "ru_shoulderpads","sso_shoulderpads"}){
            assertEquals(new ArmorLoad(3,5),ArmorLoad.classify("SHOULDERPADS",id));
        }
        assertEquals(new ArmorLoad(1,3),ArmorLoad.classify("CHESTPLATE","ratnik_crew_vest"));
        assertEquals(new ArmorLoad(2,8),ArmorLoad.classify("CHESTPLATE","ratnik_chestplate_variant"));
        assertEquals(new ArmorLoad(3,20),ArmorLoad.classify("CHESTPLATE","nato_mg_chestplate_woodland"));
        assertEquals(new ArmorLoad(3,10),ArmorLoad.classify("HELMET","rys_t_camo_helmet"));
        assertNull(ArmorLoad.classify("UNIFORM","ratnik_uniform"));
        assertNull(ArmorLoad.classify("BOOTS","beta7_boots"));
    }
    @Test void taczWeaponClasses(){
        assertEquals(3,StaminaRules.weaponWeight("pistol"));
        assertEquals(7,StaminaRules.weaponWeight("smg"));
        assertEquals(9,StaminaRules.weaponWeight("shotgun"));
        assertEquals(10,StaminaRules.weaponWeight("rifle"));
        assertEquals(13,StaminaRules.weaponWeight("sniper"));
        assertEquals(13,StaminaRules.weaponWeight("dmr"));
        assertEquals(16,StaminaRules.weaponWeight("mg"));
        assertEquals(16,StaminaRules.weaponWeight("rpg"));
        assertEquals(10,StaminaRules.weaponWeight("unknown-addon"));
    }
    @Test void newArmorAndLoadBands(){
        assertEquals(new ArmorLoad(3,20),ArmorLoad.classify("CHESTPLATE","insurgency_commander_chestplate"));
        assertEquals(new ArmorLoad(3,10),ArmorLoad.classify("HELMET","insurgency_commander_helmet"));
        assertNull(ArmorLoad.balanced("HELMET","insurgency_commander_helmet"));
        assertNull(ArmorLoad.balanced("CHESTPLATE","insurgency_commander_chestplate"));
        assertEquals(new ArmorLoad.ArmorStats(7,2),ArmorLoad.balanced("CHESTPLATE","iz_chestplate_desert"));
        assertEquals(new ArmorLoad.ArmorStats(6,1),ArmorLoad.balanced("VEST","ratnik_crew_vest"));
        assertEquals(new ArmorLoad.ArmorStats(2,2),ArmorLoad.balanced("HELMET","iz_helmet_desert"));
        assertEquals(new ArmorLoad.ArmorStats(2,1),ArmorLoad.balanced("HELMET","ratnik_crew_helmet"));
        assertNull(ArmorLoad.balanced("SHOULDERPADS","beta7_shoulderpads"));
        assertEquals(115,StaminaRules.load(35,80,35));
        assertEquals(0,StaminaRules.overload(80));
        assertEquals(0,StaminaRules.overload(80.00000000001));
        assertEquals(1,StaminaRules.overload(80.01));
        assertFalse(StaminaRules.overloadBlocks(90));
        assertTrue(StaminaRules.overloadBlocks(90.01));
        assertEquals(1,StaminaRules.overload(99.99));
        assertEquals(2,StaminaRules.overload(100));
        assertEquals(2,StaminaRules.overload(110));
        assertEquals(.75f,StaminaRules.meleeMultiplier(0));
        assertEquals(1f,StaminaRules.meleeMultiplier(.01));
    }
    @Test void splitInventoryAndCap(){
        for(int max:new int[]{1,16,64,99}){
            double pieces=0;
            for(int i=0;i<max;i++)pieces+=StaminaRules.stacks(1,max);
            assertEquals(StaminaRules.stacks(max,max),pieces,1e-10);
        }
        assertEquals(1.3,StaminaRules.load(0,1));
        assertEquals(80,StaminaRules.load(35,400));
        assertEquals(47.1,StaminaRules.load(12,27),1e-8);
        assertEquals(4.5,StaminaRules.load(0,0,0,9),1e-8);
        assertEquals(4.5,StaminaRules.load(0,0,0,54),1e-8);
        assertEquals(2.5,StaminaRules.load(0,0,0,5),1e-8);
        assertEquals(100.9,StaminaRules.load(35,33,23,0),1e-8);
        assertTrue(StaminaRules.load(35,33,35,0)>=100);
        assertTrue(StaminaRules.load(35,24,35,9)<StaminaRules.load(35,33,35,0));
    }
    @Test void sprintAndRest(){
        var e=new StaminaRules();
        for(int i=0;i<499;i++)e.drain(4.0/20);
        assertFalse(e.exhausted);
        e.drain(.2);
        assertTrue(e.exhausted);
        assertEquals(.65,e.resistance(),1e-8);
        for(int i=0;i<30;i++)e.rest(false,1);
        assertEquals(0,e.value);
        for(int i=0;i<24;i++)e.rest(false,1);
        assertTrue(e.exhausted);
        e.rest(false,1);
        assertFalse(e.exhausted);
        for(int i=0;i<100;i++)e.rest(false,1);
        assertEquals(100,e.value);
        e.drain(100);
        for(int i=0;i<230;i++)e.rest(true,1);
        assertEquals(100,e.value);
    }
    @Test void doubledRecoveryKeepsPenalties(){
        var e=new StaminaRules();
        e.value=10;
        e.rest(false,1);assertEquals(10.8,e.value,1e-8);
        e.rest(true,1);assertEquals(11.3,e.value,1e-8);
        double penalty=StaminaRules.recovery(75,500,-3);
        e.rest(false,penalty);assertEquals(11.5,e.value,1e-8);
        e.rest(true,penalty);assertEquals(11.625,e.value,1e-8);
    }
    @Test void medicalLimits(){
        int[] sample={3199,3200,3349,3350,3499,3500,3799,3800,3949,3950,4099,4100};
        int[] stages={-3,-2,-2,-1,-1,0,0,1,1,2,2,3};
        for(int i=0;i<sample.length;i++)assertEquals(stages[i],StaminaRules.temperature(sample[i]));
        assertEquals(1,StaminaRules.cost(0,3000,0,false));
        assertEquals(2.5,StaminaRules.cost(75,500,3,true));
        assertEquals(.25,StaminaRules.recovery(75,500,-3));
        assertEquals(.94,StaminaRules.recovery(12,3000,0),1e-8);
    }
}


