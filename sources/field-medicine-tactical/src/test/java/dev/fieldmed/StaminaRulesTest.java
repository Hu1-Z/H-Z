package dev.fieldmed;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StaminaRulesTest {
    @Test void splitInventoryAndCap(){
        for(int max:new int[]{1,16,64,99}){
            double pieces=0;
            for(int i=0;i<max;i++)pieces+=StaminaRules.stacks(1,max);
            assertEquals(StaminaRules.stacks(max,max),pieces,1e-10);
        }
        assertEquals(.5,StaminaRules.load(0,1));
        assertEquals(75,StaminaRules.load(35,400));
        assertEquals(25.5,StaminaRules.load(12,27));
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
        for(int i=0;i<49;i++)e.rest(false,1);
        assertTrue(e.exhausted);
        e.rest(false,1);
        assertFalse(e.exhausted);
        for(int i=0;i<200;i++)e.rest(false,1);
        assertEquals(100,e.value);
        e.drain(100);
        for(int i=0;i<430;i++)e.rest(true,1);
        assertEquals(100,e.value);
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
