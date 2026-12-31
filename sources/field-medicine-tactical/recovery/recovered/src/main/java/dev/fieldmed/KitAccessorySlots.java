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

public final class KitAccessorySlots {
   public static final int MASK = 181;
   public static final int UNIFORM = 182;
   public static final int BACKPACK = 183;
   public static final int BELT = 184;
   public static final int SHOULDERS = 185;
   public static final int DOGTAG = 186;
   private static final String[] IDS = new String[]{"mask", "uniform", "backpack", "belt", "shoulderpads", "dog_tag"};

   private KitAccessorySlots() {
   }

   static void append(Player player, Consumer<Slot> add) {
      for (String id : IDS) {
         Slot slot = ModList.get().isLoaded("curios") ? KitAccessorySlots.CuriosBridge.create(player, id) : null;
         if (slot == null && id.equals("dog_tag") && ModList.get().isLoaded("curios")) {
            slot = KitAccessorySlots.CuriosBridge.create(player, "dogtag");
         }

         add.accept((Slot)(slot == null ? new KitAccessorySlots.Disabled() : slot));
      }
   }

   private static final class CuriosBridge {
      static ICurioStacksHandler handler(Player player, String id) {
         return CuriosApi.getCuriosInventory(player).flatMap(h -> h.getStacksHandler(id)).orElse(null);
      }

      static Slot create(Player player, String id) {
         ICurioStacksHandler h = handler(player, id);
         return h != null && h.getStacks().getSlots() >= 1 && !h.getRenders().isEmpty() ? new KitAccessorySlots.CuriosBridge.SafeSlot(player, id, h) : null;
      }

      private static final class SafeSlot extends CurioSlot {
         private final Player wearer;
         private final String id;
         private final ICurioStacksHandler bound;

         SafeSlot(Player player, String id, ICurioStacksHandler h) {
            super(player, h.getStacks(), 0, id, 0, 0, h.getRenders(), h.getActiveStates(), h.canToggleRendering(), false, false);
            this.wearer = player;
            this.id = id;
            this.bound = h;
         }

         public boolean isActive() {
            return this.bound != null
               && KitAccessorySlots.CuriosBridge.handler(this.wearer, this.id) == this.bound
               && this.bound.getStacks().getSlots() > 0
               && !this.bound.getActiveStates().isEmpty()
               && (Boolean)this.bound.getActiveStates().get(0);
         }

         public ItemStack getItem() {
            return this.isActive() ? super.getItem() : ItemStack.EMPTY;
         }

         public boolean mayPlace(ItemStack stack) {
            return this.isActive()
               && KitEquipmentRules.accepts(KitEquipmentRules.targetForCurio(this.id), KitEquipmentRouting.target(stack))
               && super.mayPlace(stack);
         }

         public boolean mayPickup(Player player) {
            return player == this.wearer && this.isActive() && super.mayPickup(player);
         }

         public void set(ItemStack stack) {
            if (this.isActive()) {
               super.set(stack);
            }
         }

         public ItemStack remove(int count) {
            return this.isActive() ? super.remove(count) : ItemStack.EMPTY;
         }
      }
   }

   private static final class Disabled extends Slot {
      Disabled() {
         super(new SimpleContainer(1), 0, 0, 0);
      }

      public boolean mayPlace(ItemStack stack) {
         return false;
      }

      public boolean mayPickup(Player player) {
         return false;
      }

      public boolean isActive() {
         return false;
      }
   }
}
