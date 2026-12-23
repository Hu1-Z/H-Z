package snownee.snow.compat.diagonalblocks;

import fuzs.diagonalblocks.api.v2.impl.StarCollisionBlock;
import fuzs.diagonalblocks.world.phys.shapes.NoneVoxelShape;
import fuzs.diagonalblocks.world.phys.shapes.VoxelCollection;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import snownee.snow.block.SnowVariant;
import snownee.snow.mixin.diagonalblocks.VoxelCollectionAccess;

public interface SnowStarCollisionBlock extends StarCollisionBlock {
   default void _createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super._createBlockStateDefinition(builder);
      builder.add(new Property[]{SnowVariant.OPTIONAL_LAYERS});
   }

   static VoxelShape mergeShape(VoxelShape base, VoxelShape snow) {
      if (!(base instanceof VoxelCollectionAccess baseCollection)) {
         return Shapes.or(base, snow);
      } else {
         VoxelCollection collection = new VoxelCollection(snow);
         collection.addVoxelShape(baseCollection.getOutlineShape(), Shapes.empty());

         for (NoneVoxelShape noneVoxel : baseCollection.getNoneVoxels()) {
            collection.addVoxelShape(noneVoxel, Shapes.empty());
         }

         return collection.optimize();
      }
   }
}
