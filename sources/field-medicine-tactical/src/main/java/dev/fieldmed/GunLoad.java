package dev.fieldmed;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;

public final class GunLoad {
    private GunLoad(){}
    public static int percent(ItemStack stack){
        if(stack.isEmpty()||!(stack.getItem() instanceof IGun gun))return 0;
        return TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
            .map(index->typePercent(index.getType())).orElse(10);
    }
    static int typePercent(String type){
        return switch(type.toLowerCase(Locale.ROOT)){
            case "pistol" -> 3;
            case "smg" -> 7;
            case "shotgun" -> 9;
            case "sniper","sniper_rifle","dmr" -> 13;
            case "mg","machine_gun","lmg","hmg","launcher","rpg" -> 16;
            default -> 10; // rifles and unknown add-on classes
        };
    }
}
