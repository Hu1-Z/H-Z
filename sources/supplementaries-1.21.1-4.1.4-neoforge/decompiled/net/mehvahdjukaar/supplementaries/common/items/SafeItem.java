package net.mehvahdjukaar.supplementaries.common.items;

import java.util.Optional;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.InventoryViewTooltip;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkClientCompat;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.integration.ShulkerBoxTooltipCompat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

public class SafeItem extends BlockItem {
   public SafeItem(Block blockIn, Properties builder) {
      super(blockIn, builder);
   }

   public boolean canFitInsideContainerItems() {
      return false;
   }

   public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack incoming, Slot slot, ClickAction action, Player player, SlotAccess accessor) {
      return CompatHandler.QUARK && QuarkCompat.isShulkerDropInOn()
         ? ItemsUtil.tryInteractingWithContainerItem(stack, incoming, slot, action, player, true)
         : false;
   }

   public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
      return CompatHandler.QUARK && QuarkCompat.isShulkerDropInOn()
         ? ItemsUtil.tryInteractingWithContainerItem(stack, slot.getItem(), slot, action, player, false)
         : false;
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
      boolean quarkTooltip = CompatHandler.QUARK && QuarkClientCompat.canRenderBlackboardTooltip();
      boolean sbtTooltip = CompatHandler.SHULKER_BOX_TOOLTIP && ShulkerBoxTooltipCompat.hasPreviewProvider(pStack);
      if (quarkTooltip && !sbtTooltip) {
         ItemContainerContents container = (ItemContainerContents)pStack.get(DataComponents.CONTAINER);
         if (container != null && container.stream().anyMatch(s -> !s.isEmpty())) {
            return Optional.of(new InventoryViewTooltip(container, CommonConfigs.Functional.SACK_SLOTS.get(), null));
         }
      }

      return Optional.empty();
   }
}
