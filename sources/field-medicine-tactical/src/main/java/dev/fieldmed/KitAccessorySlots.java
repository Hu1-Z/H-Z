package dev.fieldmed;

import java.util.function.Consumer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/** Fixed indices are identical on both sides, even if an optional handler is absent.
 * Never store an actual item in a client-only or fabricated equipment slot. */
public final class KitAccessorySlots {
    public static final int MASK=181, UNIFORM=182, BACKPACK=183, BELT=184, SHOULDERS=185, DOGTAG=186;
    private static final String[] IDS={"mask","uniform","backpack","belt","shoulderpads","dog_tag"};
    private KitAccessorySlots(){}
    static void append(Player player,Consumer<Slot> add){
        for(String id:IDS){
            Slot slot=ModList.get().isLoaded("curios")?CuriosBridge.create(player,id):null;
            if(slot==null&&id.equals("dog_tag")&&ModList.get().isLoaded("curios"))slot=CuriosBridge.create(player,"dogtag");
            add.accept(slot==null?new Disabled():slot);
        }
    }
    private static final class Disabled extends Slot {
        Disabled(){super(new SimpleContainer(1),0,0,0);}
        @Override public boolean mayPlace(ItemStack stack){return false;}
        @Override public boolean mayPickup(Player player){return false;}
        @Override public boolean isActive(){return false;}
    }
    private static final class CuriosBridge {
        static ICurioStacksHandler handler(Player player,String id){
            return CuriosApi.getCuriosInventory(player).flatMap(h->h.getStacksHandler(id)).orElse(null);
        }
        static Slot create(Player player,String id){
            ICurioStacksHandler h=handler(player,id);
            return h==null||h.getStacks().getSlots()<1||h.getRenders().isEmpty()?null:new SafeSlot(player,id,h);
        }
        private static final class SafeSlot extends CurioSlot {
            private final Player wearer;
            private final String id;
            private final ICurioStacksHandler bound;
            SafeSlot(Player player,String id,ICurioStacksHandler h){
                super(player,h.getStacks(),0,id,0,0,h.getRenders(),h.getActiveStates(),h.canToggleRendering(),false,false);
                this.wearer=player;this.id=id;this.bound=h;
            }
            @Override public boolean isActive(){
                return bound!=null&&handler(wearer,id)==bound&&bound.getStacks().getSlots()>0
                    &&!bound.getActiveStates().isEmpty()&&bound.getActiveStates().get(0);
            }
            @Override public ItemStack getItem(){return isActive()?super.getItem():ItemStack.EMPTY;}
            @Override public boolean mayPlace(ItemStack stack){return isActive()&&KitEquipmentRules.accepts(KitEquipmentRules.targetForCurio(id),KitEquipmentRouting.target(stack))&&super.mayPlace(stack);}
            @Override public boolean mayPickup(Player player){return player==wearer&&isActive()&&super.mayPickup(player);}
            @Override public void set(ItemStack stack){if(isActive())super.set(stack);}
            @Override public ItemStack remove(int count){return isActive()?super.remove(count):ItemStack.EMPTY;}
        }
    }
}
