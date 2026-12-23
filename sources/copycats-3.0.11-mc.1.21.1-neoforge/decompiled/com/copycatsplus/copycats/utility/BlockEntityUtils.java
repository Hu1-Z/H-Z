package com.copycatsplus.copycats.utility;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.mixin.foundation.copycat.BlockEntityAccessor;
import com.copycatsplus.copycats.utility.neoforge.BlockEntityUtilsImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class BlockEntityUtils {
   public static void redraw(BlockEntity blockEntity) {
      Level level = blockEntity.getLevel();
      if (level != null) {
         if (level.isClientSide()) {
            requestModelDataUpdate(blockEntity);
         } else {
            blockEntity.setChanged();
         }

         BlockState state = blockEntity.getBlockState();
         level.sendBlockUpdated(blockEntity.getBlockPos(), state, state, 16);
         updateLight(blockEntity);
      }
   }

   public static void saveMetadata(BlockEntity blockEntity, CompoundTag tag) {
      ((BlockEntityAccessor)blockEntity).callSaveMetadata(tag);
   }

   @ExpectPlatform
   @Transformed
   public static void requestModelDataUpdate(BlockEntity blockEntity) {
      BlockEntityUtilsImpl.requestModelDataUpdate(blockEntity);
   }

   @ExpectPlatform
   @Transformed
   public static void updateLight(BlockEntity blockEntity) {
      BlockEntityUtilsImpl.updateLight(blockEntity);
   }

   public static int getLightEmission(BlockEntity blockEntity) {
      if (!(blockEntity instanceof IMultiStateCopycatBlockEntity multiStateBE)) {
         return blockEntity instanceof ICopycatBlockEntity copycatBE
            ? copycatBE.getMaterial().getLightEmission(copycatBE.getLevel(), copycatBE.getBlockPos())
            : 0;
      } else {
         int light = 0;

         for (BlockState material : multiStateBE.getMaterialItemStorage().getAllMaterials()) {
            light = Math.max(light, material.getLightEmission(multiStateBE.getLevel(), multiStateBE.getBlockPos()));
         }

         return light;
      }
   }
}
