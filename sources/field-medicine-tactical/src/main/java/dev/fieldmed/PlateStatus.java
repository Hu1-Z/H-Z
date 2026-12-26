package dev.fieldmed;

import com.raiiiden.fracturepoint.plate.PlateCarrier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Authoritative F/B status in the existing medical snapshot. -1 = no supported side. */
public final class PlateStatus {
    private PlateStatus(){}
    public static final String FRONT="plateFront",BACK="plateBack";
    public static void add(CompoundTag snapshot,Player player){
        ItemStack chest=player.getItemBySlot(EquipmentSlot.CHEST);
        snapshot.putFloat(FRONT,local(chest,true));
        snapshot.putFloat(BACK,local(chest,false));
    }
    public static float resolve(CompoundTag snapshot,ItemStack chest,boolean front){
        String key=front?FRONT:BACK;
        if(snapshot.contains(key,99))return PlateValues.normalize(snapshot.getFloat(key));
        return local(chest,front);
    }
    public static float local(ItemStack chest,boolean front){
        return Pockets.FP?Bridge.integrity(chest,front):-1f;
    }
    private static final class Bridge{
        static float integrity(ItemStack armor,boolean front){
            var side=front?PlateCarrier.Side.FRONT:PlateCarrier.Side.BACK;
            if(armor.isEmpty())return -1f;
            var data=PlateCarrier.get(armor,side);
            if(data!=null)return PlateValues.normalize(Math.max(0f,data.integrity()));
            return PlateCarrier.hasSide(armor,side)?0f:-1f;
        }
    }
}
