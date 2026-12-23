package net.conczin.immersive_furniture.block;

import java.util.List;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.InteractionManager;
import net.conczin.immersive_furniture.block.entity.FurnitureOffsetHolder;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.entity.SittingEntity;
import net.conczin.immersive_furniture.item.FurnitureItem;
import net.conczin.immersive_furniture.item.Items;
import net.conczin.immersive_furniture.network.Network;
import net.conczin.immersive_furniture.network.s2c.FurnitureInteractMessage;
import net.conczin.immersive_furniture.network.s2c.PoseOffsetMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public abstract class BaseFurnitureBlock extends Block implements SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public BaseFurnitureBlock(Properties properties) {
      super(properties);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return stack.is(Items.MALLET) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : super.useItemOn(stack, state, level, pos, player, hand, hit);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      FurnitureData data = this.getData(state, level, pos);
      if (data != null) {
         Vec3 subOffset = getSubOffset(level, pos);
         Vec3 click = new Vec3(
            hit.getLocation().x - pos.getX() - subOffset.x, hit.getLocation().y - pos.getY() - subOffset.y, hit.getLocation().z - pos.getZ() - subOffset.z
         );
         FurnitureData.PoseOffset offset = data.getClosestPose(click, (Direction)state.getValue(FACING));
         boolean consume = false;
         if (offset != null) {
            InteractionManager.INSTANCE.addInteraction(player, pos, offset);
            if (offset.pose() == Pose.SLEEPING) {
               startSleeping(pos, player, offset);
            } else if (offset.pose() == Pose.SITTING) {
               startSitting(data, level, pos, (Direction)state.getValue(FACING), player, offset);
            }

            consume = true;
         }

         consume = this.trigger(data, state, level, pos, data.toggleWithRightClick) || consume;
         return consume ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public boolean trigger(FurnitureData data, BlockState state, Level level, BlockPos pos, boolean toggle) {
      boolean consume = false;
      if (toggle) {
         BlockState var12 = (BlockState)state.cycle(ACTIVE);
         state = this.toggleLight(data, var12, level, pos);
         level.setBlock(pos, state, data.getUniqueSolidStates().size() > 1 ? 3 : 7);
         consume = true;
      }

      boolean active = (Boolean)state.getValue(ACTIVE);
      boolean hasInteractEffects = data.hasInteractEffects(active ? 1 : 0);
      if (level instanceof ServerLevel serverLevel && hasInteractEffects) {
         FurnitureInteractMessage message = new FurnitureInteractMessage(pos, active);
         int maxDist = Config.getInstance().maximumInteractDistance;
         serverLevel.getServer().getPlayerList().getPlayers().forEach(p -> {
            double dist = pos.distToCenterSqr(p.getX(), p.getY(), p.getZ());
            if (maxDist <= 0 || dist < maxDist * maxDist) {
               Network.sendToPlayer(message, p);
            }
         });
         consume = true;
      } else if (level.isClientSide && hasInteractEffects) {
         consume = true;
      }

      return consume;
   }

   public BlockState toggleLight(FurnitureData data, BlockState state, Level level, BlockPos pos) {
      return state;
   }

   public void onInteract(Level level, BlockState blockState, BlockPos pos, boolean active, Player player) {
      FurnitureData data = this.getData(blockState, level, pos);
      if (data != null) {
         Direction facing = (Direction)blockState.getValue(FACING);
         int state = active ? 1 : 0;
         data.playInteractSound(level, pos, state, player);
         data.emitInteractParticles(pos, facing, state, player, level::addParticle, false);
      }
   }

   private static void startSleeping(BlockPos pos, Player player, FurnitureData.PoseOffset offset) {
      if (!player.level().isClientSide) {
         FurnitureData.PoseOffset adjustedOffset = offset;
         Vec3 subOffset = getSubOffset(player.level(), pos);
         if (subOffset != Vec3.ZERO) {
            Vector3f newOffset = new Vector3f(
               offset.offset().x + (float)subOffset.x, offset.offset().y + (float)subOffset.y, offset.offset().z + (float)subOffset.z
            );
            adjustedOffset = new FurnitureData.PoseOffset(newOffset, offset.pose(), offset.rotation());
         }

         if (player instanceof ServerPlayer serverPlayer) {
            PoseOffsetMessage message = new PoseOffsetMessage(pos, adjustedOffset, serverPlayer);
            Network.sendToAllPlayers(serverPlayer.serverLevel().getServer(), message);
         }

         player.startSleepInBed(pos).ifLeft(problem -> {
            if (problem.getMessage() != null) {
               player.displayClientMessage(problem.getMessage(), true);
            }
         });
         if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.setRespawnPosition(player.level().dimension(), pos, player.getYRot(), true, true);
         }
      }
   }

   private static void startSitting(FurnitureData data, Level level, BlockPos pos, Direction direction, Player player, FurnitureData.PoseOffset offset) {
      if (!level.isClientSide) {
         Vec3 subOffset = getSubOffset(level, pos);
         Vec3 position = new Vec3(
            (double)pos.getX() + offset.offset().x + subOffset.x,
            (double)pos.getY() + offset.offset().y + subOffset.y,
            (double)pos.getZ() + offset.offset().z + subOffset.z
         );
         SittingEntity sittingEntity = new SittingEntity(level, position, pos, data.size, direction, new Vec3(player.getX(), player.getY(), player.getZ()));
         sittingEntity.setYRot(offset.rotation());
         level.addFreshEntity(sittingEntity);
         player.startRiding(sittingEntity);
         sittingEntity.clampRotation(player);
      }

      player.hasImpulse = true;
   }

   public abstract FurnitureData getData(BlockState var1, BlockGetter var2, BlockPos var3);

   public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
      FurnitureData data = this.getData(blockState, level, pos);
      if (data != null) {
         Direction facing = (Direction)blockState.getValue(FACING);
         int state = blockState.getValue(ACTIVE) ? 1 : 0;
         data.tick(level, pos, state, facing, random, level::addParticle, false, false);
      }
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = this.getOffsetShape(state, level, pos);
      return shape != null && !shape.isEmpty() ? shape : Block.box(2.0, 2.0, 2.0, 14.0, 14.0, 14.0);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = this.getOffsetShape(state, level, pos);
      return shape != null ? shape : super.getCollisionShape(state, level, pos, context);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
      if (!(Boolean)state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
         level.setBlock(pos, (BlockState)state.setValue(WATERLOGGED, true), 3);
         level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
         return true;
      } else {
         return false;
      }
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public Item asItem() {
      return Items.FURNITURE;
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack itemStack = new ItemStack(this.asItem());
      FurnitureData data = this.getData(state, level, pos);
      if (data != null) {
         FurnitureItem.setData(itemStack, data);
      }

      return itemStack;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public List<ItemStack> getDrops(BlockState state, Builder params) {
      return List.of();
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (level.isClientSide) {
         Common.clientHandler.stopFurnitureSounds(pos);
      } else {
         FurnitureData data = this.getData(state, level, pos);
         if (data != null) {
            Direction facing = (Direction)state.getValue(FACING);

            for (int x = 0; x < data.size.x; x++) {
               for (int y = 0; y < data.size.y; y++) {
                  for (int z = 0; z < data.size.z; z++) {
                     if (x != 0 || y != 0 || z != 0) {
                        BlockPos proxyPos = getProxyPosition(pos, facing, x, y, z);
                        BlockState proxyState = level.getBlockState(proxyPos);
                        if (proxyState.getBlock() instanceof FurnitureProxyBlock) {
                           level.removeBlock(proxyPos, false);
                        }
                     }
                  }
               }
            }

            AABB aabb = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + data.size.x, pos.getY() + data.size.y, pos.getZ() + data.size.z).inflate(1.0);
            level.getEntitiesOfClass(SittingEntity.class, aabb).forEach(Entity::ejectPassengers);
         }

         if (!player.isCreative()) {
            ItemStack itemStack = this.getCloneItemStack(level, pos, state);
            Block.popResource(level, pos, itemStack);
         }
      }

      super.playerWillDestroy(level, pos, state, player);
      return state;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      if (!level.isClientSide) {
         boolean powered = level.hasNeighborSignal(pos);
         if (powered != (Boolean)state.getValue(POWERED)) {
            FurnitureData data = this.getData(state, level, pos);
            if (data != null) {
               state = (BlockState)((BlockState)state.setValue(POWERED, powered)).setValue(ACTIVE, powered);
               state = this.toggleLight(data, state, level, pos);
               level.setBlock(pos, state, data.getUniqueSolidStates().size() > 1 ? 3 : 7);
               this.trigger(data, state, level, pos, false);
            }
         }
      }
   }

   public static BlockPos getProxyPosition(BlockPos basePos, Direction facing, int offsetX, int offsetY, int offsetZ) {
      int dx = 0;
      int dz = 0;
      switch (facing) {
         case NORTH:
            dz = offsetZ;
            dx = offsetX;
            break;
         case SOUTH:
            dz = -offsetZ;
            dx = -offsetX;
            break;
         case EAST:
            dx = -offsetZ;
            dz = offsetX;
            break;
         case WEST:
            dx = offsetZ;
            dz = -offsetX;
      }

      return basePos.offset(dx, offsetY, dz);
   }

   private static Vec3 getSubOffset(BlockGetter level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof FurnitureOffsetHolder holder
         ? new Vec3(holder.getSubOffsetX() / 16.0 - 0.5, holder.getSubOffsetY() / 16.0 - 0.5, holder.getSubOffsetZ() / 16.0 - 0.5)
         : Vec3.ZERO;
   }

   private VoxelShape getOffsetShape(BlockState state, BlockGetter level, BlockPos pos) {
      FurnitureData data = this.getData(state, level, pos);
      if (data == null) {
         return null;
      }

      VoxelShape shape = data.getShapeLazy((Direction)state.getValue(FACING), state.getValue(ACTIVE) ? 1 : 0, 0, 0, 0);
      if (shape == null) {
         return null;
      }

      Vec3 subOffset = getSubOffset(level, pos);
      if (subOffset != Vec3.ZERO) {
         shape = shape.move(subOffset.x, subOffset.y, subOffset.z);
      }

      return shape;
   }
}
