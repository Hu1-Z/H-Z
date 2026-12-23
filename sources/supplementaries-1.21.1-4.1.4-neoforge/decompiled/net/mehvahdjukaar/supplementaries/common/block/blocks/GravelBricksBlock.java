package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GravelBricksBlock extends Block {
   private static final VoxelShape SHAPE_HACK = Block.box(0.0, 0.01, 0.0, 16.0, 16.0, 16.0);

   public GravelBricksBlock(Properties properties) {
      super(properties);
   }

   private static boolean hasEnergyToBreak(Entity entity) {
      return !CommonConfigs.Building.GRAVEL_BRICKS_BREAKING.get()
         ? false
         : entity.getBoundingBox().getSize() > 0.5 && (entity instanceof LivingEntity || entity instanceof FallingBlockEntity);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return context instanceof EntityCollisionContext ec && ec.getEntity() instanceof Player ? SHAPE_HACK : Shapes.block();
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      super.fallOn(level, state, pos, entity, fallDistance);
      if (!level.isClientSide && !entity.isSteppingCarefully() && fallDistance > 3.0F && hasEnergyToBreak(entity)) {
         level.destroyBlock(pos, false, entity);
         if (level.getBlockEntity(pos) instanceof Container var6) {
            ;
         }
      }
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (!level.isClientSide && entity.yo < entity.getY() && hasEnergyToBreak(entity)) {
         level.destroyBlock(pos, false, entity);
         if (level.getBlockEntity(pos) instanceof Container var5) {
            ;
         }
      }

      super.entityInside(state, level, pos, entity);
   }
}
