package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class KitChestSlotTest {
    @Test void backpacksRejectedEvenIfNativeChestCategoryMatches(){
        assertFalse(KitEquipmentRules.acceptsChestGroup(3));
        assertTrue(KitEquipmentRules.acceptsChestGroup(2));
        assertTrue(KitEquipmentRules.acceptsChestGroup(-1));
    }
}
