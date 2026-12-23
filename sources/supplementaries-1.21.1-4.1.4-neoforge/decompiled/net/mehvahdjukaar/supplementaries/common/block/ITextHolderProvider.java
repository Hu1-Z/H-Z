package net.mehvahdjukaar.supplementaries.common.block;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.block.IWaxable;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.Vec3;

public interface ITextHolderProvider extends IOneUserInteractable, IWashable, IWaxable {
   TextHolder getTextHolder(int var1);

   default TextHolder getTextHolder() {
      return this.getTextHolder(0);
   }

   default TextHolder getTextHolderAt(Vec3 hit) {
      return this.getTextHolder();
   }

   default int textHoldersCount() {
      return 1;
   }

   default boolean tryWash(Level level, BlockPos pos, BlockState state, Vec3 hitVec) {
      if (this.isWaxed()) {
         this.setWaxed(false);
         return true;
      }

      boolean success = false;
      TextHolder text = this.getTextHolderAt(hitVec);
      if (!text.isEmpty(null)) {
         text.clear();
         success = true;
      }

      if (success) {
         if (this instanceof BlockEntity be) {
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
         }

         return true;
      } else {
         return false;
      }
   }

   default boolean tryAcceptingClientText(BlockPos pos, ServerPlayer player, List<List<FilteredText>> filteredText) {
      if (!this.isWaxed() && this.canBeUsedBy(pos, player) && this.isCloseEnoughToUse(player, pos)) {
         if (filteredText.size() > this.textHoldersCount()) {
            return false;
         }

         for (int i = 0; i < filteredText.size(); i++) {
            if (filteredText.get(i).size() > this.getTextHolder(i).size()) {
               return false;
            }
         }

         for (int i = 0; i < filteredText.size(); i++) {
            TextHolder holder = this.getTextHolder(i);
            holder.acceptClientMessages(player, filteredText.get(i));
         }

         this.setCurrentUser(null);
         return true;
      } else {
         Supplementaries.LOGGER.warn("Player {} just tried to change non-editable sign", player.getName().getString());
         return false;
      }
   }

   @Deprecated(forRemoval = true)
   default boolean tryOpeningTextEditGui(BlockEntity be, ServerPlayer player, ItemStack stack, Direction face) {
      return this.tryOpeningTextEditGui(be, player, stack, face, Vec3.ZERO);
   }

   default boolean tryOpeningTextEditGui(BlockEntity be, ServerPlayer player, ItemStack stack, Direction face, Vec3 hit) {
      if (this.isWaxed()) {
         return false;
      }

      boolean filtering = player.isTextFilteringEnabled();

      for (int i = 0; i < this.textHoldersCount(); i++) {
         if (!this.getTextHolder(i).hasEditableText(filtering)) {
            return false;
         }
      }

      return Utils.openGuiIfPossible(be, player, stack, face, hit);
   }

   @Deprecated(forRemoval = true)
   default ItemInteractionResult textHolderInteract(BlockEntity be, int index, Player player, InteractionHand hand, ItemStack stack, Direction face) {
      return this.textHolderInteract(be, index, player, hand, stack, face, Vec3.ZERO);
   }

   default ItemInteractionResult textHolderInteract(BlockEntity be, int index, Player player, InteractionHand hand, ItemStack stack, Direction face, Vec3 hit) {
      Level level = be.getLevel();
      BlockPos pos = be.getBlockPos();
      BlockState state = be.getBlockState();
      ItemInteractionResult result = this.getTextHolder(index).playerInteract(level, pos, player, hand, stack);
      if (result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
         result = this.tryWaxingWithItem(level, pos, player, stack);
      }

      if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
         if (!level.isClientSide && this instanceof BlockEntity te) {
            te.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
         }

         level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(player, level.getBlockState(pos)));
         return result;
      } else {
         return player instanceof ServerPlayer serverPlayer && this.tryOpeningTextEditGui(be, serverPlayer, stack, face, hit)
            ? ItemInteractionResult.CONSUME
            : ItemInteractionResult.SUCCESS;
      }
   }
}
