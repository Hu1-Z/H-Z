package net.conczin.immersive_furniture.block.entity;

import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntityTypes {
   public static BlockEntityType<FurnitureBlockEntity> FURNITURE;
   public static BlockEntityType<FurnitureOffsetBlockEntity> FURNITURE_OFFSET;

   public static void register(BlockEntityTypes.TriFunction register) {
      FURNITURE = register.apply(Common.locate("furniture"), FurnitureBlockEntity::new, Blocks.FURNITURE_ENTITY);
      FURNITURE_OFFSET = register.apply(Common.locate("furniture_offset"), FurnitureOffsetBlockEntity::new, Blocks.FURNITURE, Blocks.FURNITURE_LIGHT);
   }

   public interface BlockEntitySupplier<T extends BlockEntity> {
      T create(BlockPos var1, BlockState var2);
   }

   public interface TriFunction<E extends BlockEntity> {
      BlockEntityType<E> apply(ResourceLocation var1, BlockEntityTypes.BlockEntitySupplier<E> var2, Block... var3);
   }
}
