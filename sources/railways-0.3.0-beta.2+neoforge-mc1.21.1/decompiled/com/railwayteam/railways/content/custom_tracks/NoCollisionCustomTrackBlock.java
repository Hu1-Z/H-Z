package com.railwayteam.railways.content.custom_tracks;

import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionUtils;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NoCollisionCustomTrackBlock extends TrackBlock {
   public NoCollisionCustomTrackBlock(Properties properties, TrackMaterial material) {
      super(properties, material);
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return pLevel.getBlockEntity(pPos) instanceof TrackBlockEntity tbe && CasingCollisionUtils.shouldMakeCollision(tbe, pState)
         ? CRShapes.BOTTOM_SLAB
         : Shapes.empty();
   }
}
