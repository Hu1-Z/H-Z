package dev.fieldmed;

import com.raiiiden.fracturepoint.init.FPComponents;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class CarriedLoad {
    private CarriedLoad(){}
    public static ArmorLoad rating(ItemStack item){
        if(!Pockets.FP||item.isEmpty())return null;
        return Bridge.rating(item);
    }
    private static double units(ItemStack s){
        return s.isEmpty()?0:StaminaRules.stacks(s.getCount(),s.getMaxStackSize());
    }
    private static double contents(ItemContainerContents items){
        double count=0;
        if(items!=null)for(ItemStack s:items.nonEmptyItems())count+=units(s);
        return count;
    }
    static double calculate(ServerPlayer p){
        double stacks=units(p.getOffhandItem());
        int weapons=0;
        for(int slot=0;slot<p.getInventory().items.size();slot++){
            ItemStack item=p.getInventory().items.get(slot);
            if(slot<3&&Pockets.gun(item))weapons+=GunLoad.percent(item);
            else stacks+=units(item);
        }
        return Pockets.FP?Bridge.worn(p,stacks,weapons):StaminaRules.load(0,stacks,weapons);
    }
    private static final class Bridge {
        static ArmorLoad rating(ItemStack item){
            var def=Gear.of(item);
            return def==null||ClothPocketCapacity.hzcloth(def.info().namespace())?null:ArmorLoad.classify(def.category().name(),def.info().id());
        }
        static double worn(ServerPlayer p,double stacks,int weapons){
            int armor=0;
            double backpack=0;
            for(ItemStack item:FractureGear.worn(p)){
                ArmorLoad r=rating(item);
                if(r!=null)armor+=r.percent();
                // Use canonical components, never menu mirrors or preview copies.
                int group=Pockets.group(item);
                if(group>=0){
                    var pockets=item.get(DataComponents.CONTAINER);
                    var storage=item.get(FPComponents.STORAGE.get());
                    double carried=contents(pockets);
                    if(storage!=pockets)carried+=contents(storage);
                    if(group==3)backpack+=carried;
                    else stacks+=carried;
                }
            }
            return StaminaRules.load(armor,stacks,weapons,backpack);
        }
    }
}



