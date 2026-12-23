package net.mehvahdjukaar.supplementaries.common.utils;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacement;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.BlockPlacerItem;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.events.overrides.InteractEventsHandler;
import net.mehvahdjukaar.supplementaries.common.utils.platform.ItemsUtilImpl;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ItemsUtil {
   private static final Component UNKNOWN_CONTENTS = Component.translatable("container.shulkerBox.unknownContents");

   @Nullable
   public static BlockState getPlacementState(BlockPlaceContext context, Block block) {
      return BlockPlacerItem.get().mimicGetPlacementState(context, block);
   }

   public static InteractionResult place(BlockPlaceContext context, Block blockToPlace) {
      return place(context, blockToPlace, null);
   }

   public static InteractionResult place(BlockPlaceContext context, Block blockToPlace, @Nullable SoundType placeSound) {
      return BlockPlacerItem.get().mimicPlace(context, blockToPlace, placeSound);
   }

   public static InteractionResult place(Item item, BlockPlaceContext pContext) {
      Player player = pContext.getPlayer();
      ItemStack stack = pContext.getItemInHand();
      Level level = pContext.getLevel();
      BlockHitResult hit = pContext.getHitResult();
      InteractionResult overrideResult = InteractEventsHandler.onItemUsedOnBlockHP(player, level, stack, InteractionHand.MAIN_HAND, hit);
      if (overrideResult.consumesAction()) {
         return overrideResult;
      } else {
         overrideResult = InteractEventsHandler.onItemUsedOnBlock(player, level, stack, InteractionHand.MAIN_HAND, hit);
         if (overrideResult.consumesAction()) {
            return overrideResult;
         } else {
            AdditionalItemPlacement placement = AdditionalItemPlacementsAPI.getBehavior(item);
            if (placement != null) {
               return placement.overridePlace(pContext);
            } else {
               return item instanceof BlockItem bi ? SuppPlatformStuff.placeBlockItem(bi, pContext) : InteractionResult.PASS;
            }
         }
      }
   }

   public static boolean tryInteractingWithContainerItem(
      ItemStack containerStack, ItemStack incoming, Slot slot, ClickAction action, Player player, boolean inSlot
   ) {
      if (action != ClickAction.PRIMARY) {
         if (incoming.isEmpty()) {
            if (!inSlot) {
               return extractFromContainerItemIntoSlot(player, containerStack, slot);
            }
         } else if (addToContainerItem(player, containerStack, incoming, slot, true, inSlot)) {
            return addToContainerItem(player, containerStack, incoming, slot, false, inSlot);
         }
      }

      return false;
   }

   public static void addShulkerLikeTooltips(ItemStack stack, List<Component> tooltip) {
      if (stack.has(DataComponents.CONTAINER_LOOT)) {
         tooltip.add(UNKNOWN_CONTENTS);
      }

      int i = 0;
      int j = 0;

      for (ItemStack itemStack : ((ItemContainerContents)stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).nonEmptyItems()) {
         j++;
         if (i <= 4) {
            i++;
            tooltip.add(Component.translatable("container.shulkerBox.itemCount", new Object[]{itemStack.getHoverName(), itemStack.getCount()}));
         }
      }

      if (j - i > 0) {
         tooltip.add(Component.translatable("container.shulkerBox.more", new Object[]{j - i}).withStyle(ChatFormatting.ITALIC));
      }
   }

   public static boolean addToContainerItem(Player var0, ItemStack var1, ItemStack var2, Slot var3, boolean var4, boolean var5) {
      return ItemsUtilImpl.addToContainerItem(var0, var1, var2, var3, var4, var5);
   }

   public static boolean extractFromContainerItemIntoSlot(Player var0, ItemStack var1, Slot var2) {
      return ItemsUtilImpl.extractFromContainerItemIntoSlot(var0, var1, var2);
   }

   public static float getEncumbermentFromInventory(ServerPlayer var0) {
      return ItemsUtilImpl.getEncumbermentFromInventory(var0);
   }

   public static IKeyLockable.KeyStatus getPlayerKeyStatus(Player var0, String var1) {
      return ItemsUtilImpl.getPlayerKeyStatus(var0, var1);
   }

   public static ItemStack tryExtractingItem(Level var0, Direction var1, BlockPos var2, BlockEntity var3) {
      return ItemsUtilImpl.tryExtractingItem(var0, var1, var2, var3);
   }

   public static ItemStack tryAddingItem(ItemStack var0, Level var1, Entity var2) {
      return ItemsUtilImpl.tryAddingItem(var0, var1, var2);
   }

   public static ItemStack tryAddingItem(ItemStack var0, Level var1, Direction var2, BlockPos var3, BlockState var4, BlockEntity var5) {
      return ItemsUtilImpl.tryAddingItem(var0, var1, var2, var3, var4, var5);
   }
}
