package com.railwayteam.railways.content.conductor.vent;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.vent.neoforge.VentBlockImpl;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class VentBlock extends CopycatBlock implements IWrenchable {
   public static final BooleanProperty CONDUCTOR_VISIBLE = BooleanProperty.create("conductor_visible");
   public static final VoxelShape COLLISION_SHAPE = Block.box(1.0, 1.0, 1.0, 15.0, 15.0, 15.0);
   public static final VoxelShape OUTLINE_SHAPE = CRShapes.BLOCK;

   protected VentBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(CONDUCTOR_VISIBLE, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{CONDUCTOR_VISIBLE}));
   }

   public static VentBlock create(Properties properties) {
      return VentBlockImpl.create(properties);
   }

   public boolean canFaceBeOccluded(BlockState state, Direction face) {
      return true;
   }

   public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
      return true;
   }

   protected Optional<BlockPos> getTeleportTarget(Level level, BlockPos start, Direction prevDirection) {
      Set<BlockPos> visited = new HashSet<>();
      MutableBlockPos end = start.mutable();
      int panic = (Integer)CRConfigs.server().conductors.maxVentLength.get();

      label68:
      while (panic-- >= 0) {
         end.move(prevDirection);
         if (visited.contains(end)) {
            return Optional.empty();
         }

         if (level.getBlockState(end).getBlock() == this) {
            visited.add(end.immutable());
         } else {
            end.move(prevDirection.getOpposite());

            for (Direction direction : Direction.values()) {
               if (direction != prevDirection && direction != prevDirection.getOpposite()) {
                  end.move(direction);
                  if (visited.contains(end)) {
                     return Optional.empty();
                  }

                  if (level.getBlockState(end).getBlock() == this) {
                     visited.add(end.immutable());
                     prevDirection = direction;
                     continue label68;
                  }

                  end.move(direction.getOpposite());
               }
            }

            end.move(prevDirection);
            if (level.getBlockState(end).isAir()) {
               return Optional.of(end.immutable());
            }

            end.move(prevDirection.getOpposite());

            for (Direction direction : Direction.values()) {
               if (direction != prevDirection && direction != prevDirection.getOpposite()) {
                  end.move(direction);
                  if (visited.contains(end)) {
                     return Optional.empty();
                  }

                  if (level.getBlockState(end).isAir()) {
                     return Optional.of(end.immutable());
                  }

                  end.move(direction.getOpposite());
               }
            }

            return Optional.empty();
         }
      }

      return Optional.empty();
   }

   protected boolean teleportConductorInternal(Level level, BlockPos start, ConductorEntity conductor, @Nullable Direction prevDirection) {
      if (prevDirection == null) {
         BlockPos normal = conductor.blockPosition().subtract(start);
         prevDirection = Direction.fromDelta(normal.getX(), normal.getY(), normal.getZ());
         if (prevDirection == null) {
            prevDirection = Direction.NORTH;
         } else {
            prevDirection = prevDirection.getOpposite();
         }
      }

      Optional<BlockPos> target = this.getTeleportTarget(level, start, prevDirection);
      if (target.isPresent()) {
         BlockPos end = target.get();
         if (!level.getBlockState(end.above()).isAir()) {
            end = end.below();
         }

         conductor.teleportToForce(end.getX() + 0.5, end.getY() + 0.0, end.getZ() + 0.5);
         return true;
      } else {
         return false;
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel && ConductorEntity.isPlayerDisguised(player)) {
         Direction direction = hit.getDirection().getOpposite();
         Optional<BlockPos> target = this.getTeleportTarget(level, pos, direction);
         if (target.isPresent()) {
            BlockPos end = target.get();
            if (!level.getBlockState(end.above()).isAir()) {
               end = end.below();
            }

            serverPlayer.teleportTo(serverLevel, end.getX() + 0.5, end.getY() + 0.0, end.getZ() + 0.5, serverPlayer.getYRot(), serverPlayer.getXRot());
            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   public void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
      super.entityInside(state, level, pos, entity);
      this.teleportConductor(level, pos, entity, null);
   }

   public void teleportConductor(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity, @Nullable Direction direction) {
      if (!level.isClientSide) {
         if (entity instanceof ConductorEntity conductor) {
            if (direction != null || conductor.ventCooldown <= 0) {
               this.teleportConductorInternal(level, pos, conductor, direction);
            }

            conductor.ventCooldown = 20;
         }
      }
   }

   @NotNull
   public VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      return context instanceof EntityCollisionContext ec && ec.getEntity() instanceof ConductorEntity ? COLLISION_SHAPE : OUTLINE_SHAPE;
   }

   @NotNull
   public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      return OUTLINE_SHAPE;
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      throw new AssertionError();
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      throw new AssertionError();
   }
}
