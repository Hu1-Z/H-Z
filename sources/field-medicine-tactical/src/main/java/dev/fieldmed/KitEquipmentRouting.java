package dev.fieldmed;

import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.world.item.ItemStack;

/** Uses the FP category, not the broad vanilla equipment-slot type. */
final class KitEquipmentRouting {
    private KitEquipmentRouting(){}
    static int target(ItemStack stack){
        if(stack.isEmpty()||!Pockets.FP)return KitEquipmentRules.UNKNOWN;
        return Bridge.target(stack);
    }
    private static final class Bridge{
        static int target(ItemStack stack){
            var gear=Gear.of(stack);
            if(gear==null)return KitEquipmentRules.UNKNOWN;
            int target=KitEquipmentRules.targetForCategory(gear.category().name());
            if(target>=0)return target;
            for(String id:gear.curios()){
                int curio=KitEquipmentRules.targetForCurio(id);
                if(curio>=0)return curio;
            }
            return KitEquipmentRules.UNREPRESENTED;
        }
    }
}
