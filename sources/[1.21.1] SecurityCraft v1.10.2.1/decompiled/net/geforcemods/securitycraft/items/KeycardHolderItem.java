package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.inventory.ItemContainer;
import net.geforcemods.securitycraft.inventory.KeycardHolderMenu;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class KeycardHolderItem extends Item {
   public static final ResourceLocation COUNT_PROPERTY = SecurityCraft.resLoc("keycard_count");

   public KeycardHolderItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      final ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide) {
         player.openMenu(new MenuProvider() {
            public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player playerx) {
               return new KeycardHolderMenu(id, playerInventory, ItemContainer.keycardHolder(stack));
            }

            public Component getDisplayName() {
               return stack.getHoverName();
            }
         });
      }

      return InteractionResultHolder.consume(stack);
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return !oldStack.is(newStack.getItem());
   }

   public static int getCardCount(ItemStack stack) {
      return (int)((ItemContainerContents)stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY))
         .stream()
         .filter(item -> item.getItem() instanceof KeycardItem)
         .count();
   }
}
