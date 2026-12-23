package com.raiiiden.packengine.client;

import com.raiiiden.packengine.client.anim.ItemAnimations;
import com.raiiiden.packengine.client.anim.ThirdPersonArms;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimController;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class PackEngineRig {
   private PackEngineRig() {
   }

   public static ItemStack stack(Item item, String rig) {
      if (!(item instanceof PackEngineItem)) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = new ItemStack(item);
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString("PackEngineRig", rig));
      return stack;
   }

   @Nullable
   public static String key(ItemStack stack) {
      return ItemAnimations.rigKey(stack);
   }

   @Nullable
   public static AnimController controller(ItemStack stack) {
      String rig = key(stack);
      return rig != null && stack.getItem() instanceof PackEngineItem item ? ItemAnimations.rig(item, rig).controller() : null;
   }

   public static boolean play(ItemStack stack, String clip, int transitionTicks) {
      AnimController controller = controller(stack);
      if (controller == null) {
         return false;
      }

      controller.setTransitionLength(transitionTicks);
      controller.forceAnimationReset();
      return controller.tryTriggerAnimation(PackEngineItem.extraTriggerKey(clip));
   }

   public static void stop(ItemStack stack) {
      AnimController controller = controller(stack);
      if (controller != null) {
         controller.stopTriggeredAnimation();
      }
   }

   public static boolean playOn(int entityId, Item rigItem, String clip, int transitionTicks) {
      if (rigItem instanceof PackEngineItem item) {
         return item.getDefinition().extraAnimation(clip) == null
            ? false
            : ThirdPersonArms.playOn(entityId, item, stack(rigItem, "packengine:entity/" + entityId), clip, transitionTicks);
      } else {
         return false;
      }
   }

   public static void stopOn(int entityId) {
      ThirdPersonArms.stopOn(entityId);
   }

   public static void firstPersonSource(Supplier<ItemStack> source) {
      ViewBob.addSource(source);
   }

   public static boolean playingOn(int entityId) {
      return ThirdPersonArms.playingOn(entityId);
   }
}
