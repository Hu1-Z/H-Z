package com.railwayteam.railways.content.custom_tracks.wide_gauge;

import com.railwayteam.railways.content.custom_tracks.NoCollisionCustomTrackBlock;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WideGaugeTrackBlock extends TrackBlock {
   public WideGaugeTrackBlock(Properties properties, TrackMaterial material) {
      super(properties, material);
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return CRTrackMaterials.getBaseFromWide(this.getMaterial()).getBlock() instanceof NoCollisionCustomTrackBlock noCollisionBlock
         ? noCollisionBlock.getCollisionShape(pState, pLevel, pPos, pContext)
         : super.getCollisionShape(pState, pLevel, pPos, pContext);
   }
}
