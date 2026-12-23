package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blockentities.DisplayCaseBlockEntity;
import net.geforcemods.securitycraft.inventory.CustomizeBlockMenu;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class UniversalBlockModifierItem extends Item {
   public UniversalBlockModifierItem(Properties properties) {
      super(properties);
   }

   public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
      final Level level = ctx.getLevel();
      final BlockPos pos = ctx.getClickedPos();
      final BlockEntity be = level.getBlockEntity(pos);
      Player player = ctx.getPlayer();
      if (be instanceof DisplayCaseBlockEntity displayCase && displayCase.isOpen() && displayCase.getDisplayedStack().isEmpty()) {
         return InteractionResult.PASS;
      } else {
         if (!(be instanceof IModuleInventory)) {
            return InteractionResult.PASS;
         }

         if (be instanceof IOwnable ownable && !ownable.isOwnedBy(player)) {
            if (!(
               be.getBlockState().getBlock() instanceof IDisguisable db
                  && !(((BlockItem)db.getDisguisedStack(level, pos).getItem()).getBlock() instanceof IDisguisable)
            )) {
               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(this.getDescriptionId()),
                  Utils.localize("messages.securitycraft:notOwned", PlayerUtils.getOwnerComponent(ownable.getOwner())),
                  ChatFormatting.RED
               );
            }

            return InteractionResult.FAIL;
         } else {
            if (!ctx.getLevel().isClientSide) {
               player.openMenu(
                  new MenuProvider() {
                     public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player playerx) {
                        return new CustomizeBlockMenu(windowId, level, pos, inv);
                     }

                     public Component getDisplayName() {
                        return (Component)(be instanceof Nameable nameable
                           ? nameable.getDisplayName()
                           : Component.translatable(be.getBlockState().getBlock().getDescriptionId()));
                     }

                     public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                        super.writeClientSideData(menu, buffer);
                        buffer.writeBlockPos(pos);
                     }
                  }
               );
            }

            return InteractionResult.SUCCESS;
         }
      }
   }
}
