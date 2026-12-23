package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class FuelTankItem extends BlockItem {
   public FuelTankItem(Block block, Properties properties) {
      super(block, properties);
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

   protected boolean updateCustomBlockEntityTag(
      @NotNull BlockPos blockPos, Level level, Player player, @NotNull ItemStack itemStack, @NotNull BlockState blockState
   ) {
      MinecraftServer minecraftserver = level.getServer();
      if (minecraftserver == null) {
         return false;
      }

      CompoundTag nbt = null;
      CustomData beData = (CustomData)itemStack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (beData != null) {
         nbt = beData.copyTag();
      }

      if (nbt != null) {
         nbt.remove("Luminosity");
         nbt.remove("Size");
         nbt.remove("Height");
         nbt.remove("Controller");
         nbt.remove("LastKnownPos");
      }

      return super.updateCustomBlockEntityTag(blockPos, level, player, itemStack, blockState);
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
               if (FuelTankBlock.isTank(placedOnState)) {
                  FuelTankBlockEntity tankAt = (FuelTankBlockEntity)ConnectivityHandler.partAt(
                     (BlockEntityType)CRBlockEntitiesImpl.FUEL_TANK.get(), world, placedOnPos
                  );
                  if (tankAt != null) {
                     FuelTankBlockEntity controllerBE = tankAt.getControllerBE();
                     if (controllerBE != null) {
                        int width = controllerBE.width;
                        if (width != 1) {
                           int tanksToPlace = 0;
                           BlockPos startPos = face == Direction.DOWN
                              ? controllerBE.getBlockPos().below()
                              : controllerBE.getBlockPos().above(controllerBE.height);
                           if (startPos.getY() == pos.getY()) {
                              for (int xOffset = 0; xOffset < width; xOffset++) {
                                 for (int zOffset = 0; zOffset < width; zOffset++) {
                                    BlockPos offsetPos = startPos.offset(xOffset, 0, zOffset);
                                    BlockState blockState = world.getBlockState(offsetPos);
                                    if (!FuelTankBlock.isTank(blockState)) {
                                       if (!blockState.canBeReplaced()) {
                                          return;
                                       }

                                       tanksToPlace++;
                                    }
                                 }
                              }

                              if (player.isCreative() || stack.getCount() >= tanksToPlace) {
                                 for (int xOffset = 0; xOffset < width; xOffset++) {
                                    for (int zOffset = 0; zOffset < width; zOffset++) {
                                       BlockPos offsetPos = startPos.offset(xOffset, 0, zOffset);
                                       BlockState blockState = world.getBlockState(offsetPos);
                                       if (!FuelTankBlock.isTank(blockState)) {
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
