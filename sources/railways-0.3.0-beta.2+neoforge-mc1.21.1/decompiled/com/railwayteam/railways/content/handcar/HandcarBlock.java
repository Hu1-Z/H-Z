package com.railwayteam.railways.content.handcar;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class HandcarBlock extends CRBogeyBlock {
   public HandcarBlock(Properties props) {
      super(props, CRBogeyStyles.HANDCAR, BogeySizes.SMALL);
   }

   @Override
   public Vec3 getConnectorAnchorOffset() {
      return new Vec3(0.0, 0.21875, 0.25);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return CRShapes.HANDCAR;
   }

   @Override
   public double getWheelRadius() {
      return super.getWheelRadius() * 2.0;
   }
}
