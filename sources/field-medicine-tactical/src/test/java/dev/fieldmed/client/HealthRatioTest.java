package dev.fieldmed.client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HealthRatioTest {
    @Test void followsDamageAndHealing(){
        assertEquals(1f,HealthRatio.ratio(76,76,0));
        assertEquals(64f/76,HealthRatio.ratio(64,76,1),.0001f);
        assertEquals(.5f,HealthRatio.ratio(38,76,1),.0001f);
        assertEquals(0f,HealthRatio.ratio(0,76,1));
        assertEquals(1f,HealthRatio.ratio(80,76,0));
    }
    @Test void missingSnapshotUsesVanillaFallback(){
        assertEquals(.75f,HealthRatio.ratio(0,0,.75f));
        assertEquals(0f,HealthRatio.ratio(Float.NaN,76,0));
    }
}
