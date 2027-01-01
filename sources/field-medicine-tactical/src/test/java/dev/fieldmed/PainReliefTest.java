package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PainReliefTest {
    @Test void medicineAndFullHealSuppressStaleWoundVignette(){
        var s=new HealthState();
        assertTrue(s.painRelieved());
        s.hp[BodyPart.RIGHT_ARM.ordinal()]=2;
        assertFalse(s.painRelieved());
        s.coreMedicine=1200;
        assertTrue(s.painRelieved());
        s.coreMedicine=0;
        assertFalse(s.painRelieved(), "real remaining wound when medicine expires");
        s.cure=true;assertTrue(s.painRelieved());s.cure=false;
        s.hp[BodyPart.RIGHT_ARM.ordinal()]=BodyPart.RIGHT_ARM.max;
        s.blood=1300;assertFalse(s.painRelieved(), "blood-loss effect remains with real loss");
        s.blood=HealthState.MAX_BLOOD;
        s.veinBleed=true;assertFalse(s.painRelieved());
        s.veinBleed=false;assertTrue(s.painRelieved(), "full heal clears vignette");
        s.hp[BodyPart.HEAD.ordinal()]=5;assertFalse(s.painRelieved(),"new wound re-enables vignette");
    }
}
