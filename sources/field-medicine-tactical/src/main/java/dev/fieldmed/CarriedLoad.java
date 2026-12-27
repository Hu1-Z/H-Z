package dev.fieldmed;

import com.raiiiden.fracturepoint.init.FPComponents;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class CarriedLoad {
    private CarriedLoad(){}
    public record Rating(int tier,int percent){}
    public static Rating rating(ItemStack item){
        if(!Pockets.FP||item.isEmpty())return null;
        return Bridge.rating(item);
    }
    static Rating classify(String category,String id){
        boolean heavy=id.contains("machine_gunner")||id.startsWith("mashinegunner_ru")
            ||id.contains("shturmovik")||id.startsWith("killa_")||id.startsWith("tagilla_")||id.startsWith("rys_t_")
            ||id.startsWith("nato_mg_");
        boolean light=id.startsWith("ghillie_")||id.startsWith("ratnik_crew_");
        return switch(category){
            case "SHOULDERPADS" -> new Rating(3,5);
            case "CHESTPLATE","VEST" -> heavy?new Rating(3,20):light?new Rating(1,3):new Rating(2,8);
            case "HELMET" -> heavy?new Rating(3,10):light?new Rating(1,1):new Rating(2,4);
            default -> null;
        };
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
        for(ItemStack item:p.getInventory().items)stacks+=units(item);
        return Pockets.FP?Bridge.worn(p,stacks):StaminaRules.load(0,stacks);
    }
    private static final class Bridge {
        static Rating rating(ItemStack item){
            var def=Gear.of(item);
            return def==null?null:classify(def.category().name(),def.registryName().getPath());
        }
        static double worn(ServerPlayer p,double stacks){
            int armor=0;
            for(ItemStack item:FractureGear.worn(p)){
                Rating r=rating(item);
                if(r!=null)armor+=r.percent();
                // Use canonical components, never menu mirrors or preview copies.
                if(Pockets.group(item)>=0){
                    var pockets=item.get(DataComponents.CONTAINER);
                    var storage=item.get(FPComponents.STORAGE.get());
                    stacks+=contents(pockets);
                    if(storage!=pockets)stacks+=contents(storage);
                }
            }
            return StaminaRules.load(armor,stacks);
        }
    }
}
