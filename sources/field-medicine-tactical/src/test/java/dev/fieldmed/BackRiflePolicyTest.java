package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BackRiflePolicyTest{
    @Test void onlyOtherSelectedSlotsShowRifles(){
        for(int i=-1;i<=9;i++)assertEquals(i>=2&&i<9,BackRiflePolicy.show(i,true,true));
        assertFalse(BackRiflePolicy.show(4,false,true));
        assertFalse(BackRiflePolicy.show(4,true,false));
    }
}
