package ru.liko.warbornrenewed.compat;

import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import ru.liko.warbornrenewed.content.item.RebBackpackItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public final class WrbDronesIntegration {
   private WrbDronesIntegration() {
   }

   public static boolean isWrbDronesLoaded() {
      return ModList.get().isLoaded("wrbdrones");
   }

   public static boolean isCuriosLoaded() {
      return ModList.get().isLoaded("curios");
   }

   public static Optional<ItemStack> getActiveRebBackpack(Player player) {
      return !isCuriosLoaded() ? Optional.empty() : CuriosApi.getCuriosInventory(player).map(handler -> {
         Optional<ICurioStacksHandler> stacksHandler = handler.getStacksHandler("back");
         if (stacksHandler.isPresent()) {
            IDynamicStackHandler stacks = stacksHandler.get().getStacks();

            for (int i = 0; i < stacks.getSlots(); i++) {
               ItemStack stack = stacks.getStackInSlot(i);
               if (!stack.isEmpty() && stack.getItem() instanceof RebBackpackItem && RebBackpackItem.isRebEnabled(stack)) {
                  return stack;
               }
            }
         }

         return ItemStack.EMPTY;
      }).filter(stack -> !stack.isEmpty());
   }

   public static boolean hasActiveRebBackpack(Player player) {
      return getActiveRebBackpack(player).isPresent();
   }

   public static double getRebBackpackRadius(Player player) {
      return hasActiveRebBackpack(player) ? 30.0 : 0.0;
   }

   public static double getRebBackpackFactor(Entity entity) {
      if (entity != null && entity.level() != null) {
         if (!isCuriosLoaded()) {
            return 0.0;
         }

         double maxFactor = 0.0;
         double checkRadius = 40.0;

         for (Player player : entity.level().getEntitiesOfClass(Player.class, entity.getBoundingBox().inflate(checkRadius), playerx -> !playerx.isSpectator())) {
            if (hasActiveRebBackpack(player)) {
               double distance = Math.sqrt(entity.distanceToSqr(player));
               double radius = 30.0;
               if (distance <= radius) {
                  double normalized = distance / radius;
                  double factor = 1.0 - normalized;
                  factor *= factor;
                  maxFactor = Math.max(maxFactor, factor);
               }
            }
         }

         return Math.min(1.0, maxFactor);
      } else {
         return 0.0;
      }
   }

   public static boolean isInRebBackpackZone(Entity entity) {
      return getRebBackpackFactor(entity) > 0.0;
   }
}
