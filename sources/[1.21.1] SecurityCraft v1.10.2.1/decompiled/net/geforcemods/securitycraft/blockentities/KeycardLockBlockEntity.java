package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.components.KeycardData;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class KeycardLockBlockEntity extends KeycardReaderBlockEntity {
   protected Option.BooleanOption exactLevel = new Option.BooleanOption("exactLevel", true);
   private boolean setUp = false;

   public KeycardLockBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.KEYCARD_LOCK_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public ItemInteractionResult onRightClickWithActionItem(ItemStack stack, InteractionHand hand, Player player, boolean isCodebreaker, boolean isKeycardHolder) {
      if (!this.isSetUp() && this.isOwnedBy(player)) {
         if (!(stack.getItem() instanceof KeycardItem item)) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(this.getBlockState().getBlock().getDescriptionId()),
               Utils.localize("messages.securitycraft:keycard_lock.not_set_up"),
               ChatFormatting.RED
            );
            return ItemInteractionResult.FAIL;
         } else {
            boolean[] levels = new boolean[]{false, false, false, false, false};
            String keySuffix;
            if ((Boolean)this.exactLevel.get()) {
               levels[item.getLevel()] = true;
               keySuffix = "exact";
            } else {
               for (int i = item.getLevel(); i < 5; i++) {
                  levels[i] = true;
               }

               keySuffix = "above";
            }

            this.setUp = true;
            this.setAcceptedLevels(levels);
            this.setSignature(((KeycardData)stack.getOrDefault(SCContent.KEYCARD_DATA, KeycardData.DEFAULT)).signature());
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(this.getBlockState().getBlock().getDescriptionId()),
               Utils.localize("messages.securitycraft:keycard_lock.setup_successful." + keySuffix, item.getLevel() + 1),
               ChatFormatting.GREEN
            );
            return ItemInteractionResult.SUCCESS;
         }
      } else {
         return super.onRightClickWithActionItem(stack, hand, player, isCodebreaker, isKeycardHolder);
      }
   }

   public boolean isSetUp() {
      return this.setUp;
   }

   @Override
   public void reset() {
      super.reset();
      this.setUp = false;
      this.acceptedLevels = new boolean[]{false, false, false, false, false};
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      if (option == this.exactLevel) {
         boolean[] acceptedLevels = this.getAcceptedLevels();
         boolean swap = false;

         for (int i = 0; i < acceptedLevels.length; i++) {
            if (swap) {
               acceptedLevels[i] = !acceptedLevels[i];
            } else if (acceptedLevels[i]) {
               swap = true;
            }
         }
      }

      super.onOptionChanged(option);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.putBoolean("set_up", this.setUp);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.setUp = tag.getBoolean("set_up");
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DENYLIST};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.sendDenylistMessage, this.signalLength, this.disabled, this.exactLevel};
   }
}
