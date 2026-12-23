package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.registry.CREdgePointTypes;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TrackBufferBlockEntity extends DyeableBlockEntity implements TransformableBlockEntity {
   public TrackTargetingBehaviour<TrackBuffer> edgePoint;

   public TrackBufferBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      behaviours.add(this.edgePoint = new TrackTargetingBehaviour(this, CREdgePointTypes.BUFFER));
   }

   protected AABB createRenderBoundingBox() {
      return new AABB(Vec3.atCenterOf(this.worldPosition), Vec3.atCenterOf(this.edgePoint.getGlobalPosition())).inflate(2.0);
   }

   public void transform(BlockEntity blockEntity, StructureTransform transform) {
      this.edgePoint.transform(blockEntity, transform);
   }
}
