package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PlateValuesTest {
    @Test void brokenPlateIsVisibleAtZero(){
        assertEquals(0f,PlateValues.normalize(0f));
        assertEquals(.25f,PlateValues.normalize(.25f));
        assertEquals(1f,PlateValues.normalize(1.5f));
        assertEquals(-1f,PlateValues.normalize(-1f));
        assertEquals(0f,PlateValues.normalize(Float.NaN));
        assertEquals(0f,PlateValues.normalize(Float.POSITIVE_INFINITY));
    }
}
