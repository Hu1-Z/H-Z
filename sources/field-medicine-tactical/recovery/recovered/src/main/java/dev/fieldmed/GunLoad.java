package dev.fieldmed;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.item.ItemStack;

public final class GunLoad {
    private GunLoad(){}
    public static int percent(ItemStack stack){
        if(stack.isEmpty()||!(stack.getItem() instanceof IGun gun))return 0;
        return TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
            .map(index->StaminaRules.weaponWeight(index.getType())).orElse(10);
    }
}
