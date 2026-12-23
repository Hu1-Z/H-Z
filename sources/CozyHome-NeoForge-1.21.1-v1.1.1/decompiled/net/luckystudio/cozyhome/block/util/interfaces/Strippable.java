package net.luckystudio.cozyhome.block.util.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public interface Strippable {
   static Block getStrippedVersion(BlockState state) {
      ResourceLocation originalBlockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      ResourceLocation strippedBlockId = ResourceLocation.fromNamespaceAndPath(originalBlockId.getNamespace(), "stripped_" + originalBlockId.getPath());
      return (Block)BuiltInRegistries.BLOCK.get(strippedBlockId);
   }

   static ItemInteractionResult onUseWithItem(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      Block strippedBlock = getStrippedVersion(state);
      if (strippedBlock != Blocks.AIR) {
         ItemStack itemStack = player.getItemInHand(hand);
         if (itemStack.getItem() instanceof AxeItem) {
            if (!world.isClientSide) {
               world.setBlock(pos, strippedBlock.withPropertiesOf(state), 11);
               world.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
               itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }

            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }
}
