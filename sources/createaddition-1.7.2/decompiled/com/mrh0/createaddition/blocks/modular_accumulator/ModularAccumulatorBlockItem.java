package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ModularAccumulatorBlockItem extends BlockItem {
   public ModularAccumulatorBlockItem(Block block, Properties props) {
      super(block, props);
   }

   @NotNull
   public InteractionResult place(@NotNull BlockPlaceContext ctx) {
      InteractionResult initialResult = super.place(ctx);
      if (!initialResult.consumesAction()) {
         return initialResult;
      }

      this.tryMultiPlace(ctx);
      return initialResult;
   }

   private void tryMultiPlace(BlockPlaceContext ctx) {
      Player player = ctx.getPlayer();
      if (player != null) {
         if (!player.isShiftKeyDown()) {
            Direction face = ctx.getClickedFace();
            if (face.getAxis().isVertical()) {
               ItemStack stack = ctx.getItemInHand();
               Level world = ctx.getLevel();
               BlockPos pos = ctx.getClickedPos();
               BlockPos placedOnPos = pos.relative(face.getOpposite());
               BlockState placedOnState = world.getBlockState(placedOnPos);
               if (ModularAccumulatorBlock.isAccumulator(placedOnState)) {
                  if (!SymmetryWandItem.presentInHotbar(player)) {
                     ModularAccumulatorBlockEntity accumulatorAt = CAConnectivityHandler.partAt(
                        (BlockEntityType<?>)CABlockEntities.MODULAR_ACCUMULATOR.get(), world, placedOnPos
                     );
                     if (accumulatorAt != null) {
                        ModularAccumulatorBlockEntity controllerTE = accumulatorAt.getControllerBE();
                        if (controllerTE != null) {
                           int width = controllerTE.width;
                           if (width != 1) {
                              int blocksToPlace = 0;
                              BlockPos startPos = face == Direction.DOWN
                                 ? controllerTE.getBlockPos().below()
                                 : controllerTE.getBlockPos().above(controllerTE.height);
                              if (startPos.getY() == pos.getY()) {
                                 for (int xOffset = 0; xOffset < width; xOffset++) {
                                    for (int zOffset = 0; zOffset < width; zOffset++) {
                                       BlockPos offsetPos = startPos.offset(xOffset, 0, zOffset);
                                       BlockState blockState = world.getBlockState(offsetPos);
                                       if (!ModularAccumulatorBlock.isAccumulator(blockState)) {
                                          if (!blockState.canBeReplaced()) {
                                             return;
                                          }

                                          blocksToPlace++;
                                       }
                                    }
                                 }

                                 if (player.isCreative() || stack.getCount() >= blocksToPlace) {
                                    for (int xOffset = 0; xOffset < width; xOffset++) {
                                       for (int zOffset = 0; zOffset < width; zOffset++) {
                                          BlockPos offsetPos = startPos.offset(xOffset, 0, zOffset);
                                          BlockState blockState = world.getBlockState(offsetPos);
                                          if (!ModularAccumulatorBlock.isAccumulator(blockState)) {
                                             BlockPlaceContext context = BlockPlaceContext.at(ctx, offsetPos, face);
                                             player.getPersistentData().putBoolean("SilenceTankSound", true);
                                             super.place(context);
                                             player.getPersistentData().remove("SilenceTankSound");
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
