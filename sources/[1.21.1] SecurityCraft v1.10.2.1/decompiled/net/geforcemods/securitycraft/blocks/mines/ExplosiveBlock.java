package net.geforcemods.securitycraft.blocks.mines;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.IExplosive;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public abstract class ExplosiveBlock extends OwnableBlock implements IExplosive {
   protected ExplosiveBlock(Properties properties) {
      super(properties);
   }

   public ItemInteractionResult useItemOn(
      ItemStack heldItem, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (heldItem.is((Item)SCContent.MINE_REMOTE_ACCESS_TOOL.get())) {
         return ItemInteractionResult.SUCCESS;
      }

      if (heldItem.getItem() == SCContent.WIRE_CUTTERS.get() && this.isActive(level, pos) && this.isDefusable()) {
         if (this.defuseMine(level, pos)) {
            if (!player.isCreative()) {
               player.getItemInHand(hand).hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }

            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         return ItemInteractionResult.SUCCESS;
      } else if (heldItem.is(Items.FLINT_AND_STEEL) && !this.isActive(level, pos) && this.activateMine(level, pos)) {
         if (!player.isCreative()) {
            player.getItemInHand(hand).hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
         }

         level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (this.explodesWhenInteractedWith() && this.isActive(level, pos)) {
         BlockEntity be = level.getBlockEntity(pos);
         if (level.getBlockEntity(pos) instanceof ICustomizable mine) {
            for (Option<?> option : mine.customOptions()) {
               if (option instanceof Option.EntityDataWrappedOption wrapped) {
                  option = wrapped.getWrapped();
               }

               if (option instanceof Option.TargetingModeOption targetingMode && !((TargetingMode)targetingMode.get()).allowsPlayers()) {
                  return InteractionResult.PASS;
               }

               if (option instanceof Option.IgnoreOwnerOption ignoreOwner && ((IOwnable)be).isOwnedBy(player) && (Boolean)ignoreOwner.get()) {
                  return InteractionResult.PASS;
               }
            }
         }

         this.explode(level, pos);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public boolean explodesWhenInteractedWith() {
      return true;
   }

   @Override
   public boolean isDefusable() {
      return true;
   }
}
