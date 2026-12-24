package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class KitChestSlotTest {
    @Test void backpacksRejectedEvenIfNativeChestCategoryMatches(){
        assertFalse(KitChestSlot.acceptsGroup(3));
        assertTrue(KitChestSlot.acceptsGroup(2));
        assertTrue(KitChestSlot.acceptsGroup(-1));
    }
}
