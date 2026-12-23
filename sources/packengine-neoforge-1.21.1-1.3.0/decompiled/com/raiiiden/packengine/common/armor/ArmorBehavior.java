package com.raiiiden.packengine.common.armor;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface ArmorBehavior {
   @Nullable
   default InteractionResultHolder<ItemStack> use(PackEngineArmorItem item, Level level, Player player, InteractionHand hand) {
      return null;
   }

   default boolean stackedOnOther(PackEngineArmorItem item, ItemStack stack, Slot slot, ClickAction action, Player player) {
      return false;
   }

   default boolean otherStackedOnMe(
      PackEngineArmorItem item, ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access
   ) {
      return false;
   }

   default void appendHoverText(PackEngineArmorItem item, ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
   }

   default Optional<TooltipComponent> tooltipImage(PackEngineArmorItem item, ItemStack stack) {
      return Optional.empty();
   }

   default boolean canFitInsideContainerItems(PackEngineArmorItem item) {
      return true;
   }
}
