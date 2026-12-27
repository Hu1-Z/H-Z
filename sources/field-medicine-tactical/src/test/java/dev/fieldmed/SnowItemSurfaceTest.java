package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SnowItemSurfaceTest {
    @Test void allEightLayersMatchVisibleHeight(){
        for(int n=1;n<=8;n++)assertEquals(n/8d,SnowLayerHeight.of(n));
        assertEquals(0d,SnowLayerHeight.of(0));
        assertEquals(1d,SnowLayerHeight.of(9));
    }
}
