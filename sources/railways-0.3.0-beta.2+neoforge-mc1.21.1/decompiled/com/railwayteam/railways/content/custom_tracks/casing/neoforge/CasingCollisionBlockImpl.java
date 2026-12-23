package com.railwayteam.railways.content.custom_tracks.casing.neoforge;

import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CasingCollisionBlockImpl extends CasingCollisionBlock {
   public CasingCollisionBlockImpl(Properties properties) {
      super(properties);
   }

   public static CasingCollisionBlock create(Properties properties) {
      return new CasingCollisionBlockImpl(properties);
   }

   public boolean addLandingEffects(BlockState state1, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
      return true;
   }

   public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
      return true;
   }
}
