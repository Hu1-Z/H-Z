package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class KitChestSlotTest {
    @Test void categoryRoutingRejectsWrongNativeSlots(){
        assertFalse(KitEquipmentRules.accepts(6,KitEquipmentRules.targetForCategory("BACKPACK")));
        assertFalse(KitEquipmentRules.accepts(6,KitEquipmentRules.targetForCategory("UNIFORM")));
        assertFalse(KitEquipmentRules.accepts(6,KitEquipmentRules.targetForCategory("SHOULDERPADS")));
        assertTrue(KitEquipmentRules.accepts(6,KitEquipmentRules.targetForCategory("VEST")));
        assertTrue(KitEquipmentRules.accepts(6,KitEquipmentRules.UNKNOWN));
        assertFalse(KitEquipmentRules.accepts(6,KitEquipmentRules.UNREPRESENTED));
    }
    @Test void quickEquipTargetsRealSlots(){
        String[] names={"HELMET","CHESTPLATE","LEGGINGS","BOOTS","MASK","UNIFORM","BACKPACK","BELT","SHOULDERPADS"};
        int[] slots={5,6,7,8,181,182,183,184,185};
        for(int i=0;i<names.length;i++){
            int target=KitEquipmentRules.targetForCategory(names[i]);
            assertEquals(slots[i],target);
            assertTrue(KitEquipmentRules.isEquipment(target));
            for(int j:slots)assertEquals(j==target,KitEquipmentRules.accepts(j,target));
        }
        assertEquals(183,KitEquipmentRules.targetForCurio("backpack"));
        assertFalse(KitEquipmentRules.accepts(KitEquipmentRules.targetForCurio("back"),183));
        assertEquals(186,KitEquipmentRules.targetForCurio("dogtag"));
        assertEquals(186,KitEquipmentRules.targetForCurio("dog_tag"));
        assertFalse(KitEquipmentRules.isEquipment(36));
    }
}
