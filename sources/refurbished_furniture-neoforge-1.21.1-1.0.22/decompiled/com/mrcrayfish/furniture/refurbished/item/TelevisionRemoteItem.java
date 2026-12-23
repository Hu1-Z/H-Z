package com.mrcrayfish.furniture.refurbished.item;

import com.mrcrayfish.furniture.refurbished.block.TelevisionBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.TelevisionBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class TelevisionRemoteItem extends Item {
   public TelevisionRemoteItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      Vec3 start = player.getEyePosition();
      Vec3 end = start.add(player.getLookAngle().scale(16.0));
      BlockHitResult result = level.clip(new ClipContext(start, end, Block.VISUAL, Fluid.ANY, player));
      if (result.getType() != Type.BLOCK) {
         return InteractionResultHolder.fail(stack);
      }

      BlockPos pos = result.getBlockPos();
      BlockState state = level.getBlockState(pos);
      if (!state.is((net.minecraft.world.level.block.Block)ModBlocks.TELEVISION.get())) {
         return InteractionResultHolder.fail(stack);
      }

      Direction direction = (Direction)state.getValue(TelevisionBlock.DIRECTION);
      if (direction.getOpposite() != result.getDirection()) {
         return InteractionResultHolder.fail(stack);
      }

      if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TelevisionBlockEntity television) {
         television.interact();
      }

      return InteractionResultHolder.consume(stack);
   }
}
