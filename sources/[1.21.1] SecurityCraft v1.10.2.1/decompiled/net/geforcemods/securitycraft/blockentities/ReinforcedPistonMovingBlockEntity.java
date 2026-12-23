package net.geforcemods.securitycraft.blockentities;

import java.util.Iterator;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonBaseBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonHeadBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMath;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReinforcedPistonMovingBlockEntity extends BlockEntity implements IOwnable {
   private BlockState movedState;
   private CompoundTag movedBlockEntityTag;
   private Direction direction;
   private boolean extending;
   private boolean isSourcePiston;
   private static final ThreadLocal<Direction> NOCLIP = ThreadLocal.withInitial(() -> null);
   private float progress;
   private float lastProgress;
   private long lastTicked;
   private int deathTicks;
   private Owner owner = new Owner();

   public ReinforcedPistonMovingBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)SCContent.REINFORCED_PISTON_BLOCK_ENTITY.get(), pos, state);
   }

   public ReinforcedPistonMovingBlockEntity(
      BlockPos pos, BlockState state, BlockState movedState, CompoundTag tag, Direction direction, boolean extending, boolean shouldHeadBeRendered
   ) {
      this(pos, state);
      this.movedState = movedState;
      this.movedBlockEntityTag = tag;
      this.direction = direction;
      this.extending = extending;
      this.isSourcePiston = shouldHeadBeRendered;
      this.owner = Owner.fromCompound(tag);
   }

   public CompoundTag getUpdateTag(Provider lookupProvider) {
      return this.saveCustomOnly(lookupProvider);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public boolean isExtending() {
      return this.extending;
   }

   public Direction getFacing() {
      return this.direction;
   }

   public boolean isSourcePiston() {
      return this.isSourcePiston;
   }

   public float getProgress(float ticks) {
      if (ticks > 1.0F) {
         ticks = 1.0F;
      }

      return Mth.lerp(ticks, this.lastProgress, this.progress);
   }

   public float getOffsetX(float ticks) {
      return this.direction.getStepX() * this.getExtendedProgress(this.getProgress(ticks));
   }

   public float getOffsetY(float ticks) {
      return this.direction.getStepY() * this.getExtendedProgress(this.getProgress(ticks));
   }

   public float getOffsetZ(float ticks) {
      return this.direction.getStepZ() * this.getExtendedProgress(this.getProgress(ticks));
   }

   private float getExtendedProgress(float progress) {
      return this.extending ? progress - 1.0F : 1.0F - progress;
   }

   private BlockState getCollisionRelatedBlockState() {
      return !this.isExtending() && this.isSourcePiston() && this.movedState.getBlock() instanceof ReinforcedPistonBaseBlock
         ? (BlockState)((BlockState)((BlockState)((ReinforcedPistonHeadBlock)SCContent.REINFORCED_PISTON_HEAD.get())
                  .defaultBlockState()
                  .setValue(PistonHeadBlock.SHORT, this.progress > 0.25F))
               .setValue(PistonHeadBlock.TYPE, this.movedState.is((Block)SCContent.REINFORCED_STICKY_PISTON.get()) ? PistonType.STICKY : PistonType.DEFAULT))
            .setValue(DirectionalBlock.FACING, (Direction)this.movedState.getValue(DirectionalBlock.FACING))
         : this.movedState;
   }

   private static void moveCollidedEntities(Level level, BlockPos pos, float progress, ReinforcedPistonMovingBlockEntity be) {
      Direction direction = be.getMovementDirection();
      double progressChange = progress - be.progress;
      VoxelShape collisionShape = be.getCollisionRelatedBlockState().getCollisionShape(level, pos);
      if (!collisionShape.isEmpty()) {
         AABB boundingBox = moveByPositionAndProgress(pos, collisionShape.bounds(), be);
         List<Entity> list = level.getEntities(null, PistonMath.getMovementArea(boundingBox, direction, progressChange).minmax(boundingBox));
         if (!list.isEmpty()) {
            List<AABB> boundingBoxes = collisionShape.toAabbs();
            boolean isSlimeBlock = be.movedState.isSlimeBlock();
            Iterator<Entity> entities = list.iterator();

            while (true) {
               Entity entity;
               while (true) {
                  if (!entities.hasNext()) {
                     return;
                  }

                  entity = entities.next();
                  if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                     if (!isSlimeBlock) {
                        break;
                     }

                     if (!(entity instanceof ServerPlayer)) {
                        Vec3 vec3 = entity.getDeltaMovement();
                        double x = vec3.x;
                        double y = vec3.y;
                        double z = vec3.z;
                        switch (direction.getAxis()) {
                           case X:
                              x = direction.getStepX();
                              break;
                           case Y:
                              y = direction.getStepY();
                              break;
                           case Z:
                              z = direction.getStepZ();
                        }

                        entity.setDeltaMovement(x, y, z);
                        break;
                     }
                  }
               }

               double d4 = 0.0;

               for (AABB aabb : boundingBoxes) {
                  AABB movementArea = PistonMath.getMovementArea(moveByPositionAndProgress(pos, aabb, be), direction, progressChange);
                  AABB entityCollision = entity.getBoundingBox();
                  if (movementArea.intersects(entityCollision)) {
                     d4 = Math.max(d4, getMovement(movementArea, direction, entityCollision));
                     if (d4 >= progressChange) {
                        break;
                     }
                  }
               }

               if (d4 > 0.0) {
                  d4 = Math.min(d4, progressChange) + 0.01;
                  moveEntityByPiston(direction, entity, d4, direction);
                  if (!be.extending && be.isSourcePiston) {
                     fixEntityWithinPistonBase(pos, entity, direction, progressChange);
                  }
               }
            }
         }
      }
   }

   private static void moveEntityByPiston(Direction direction, Entity entity, double progress, Direction moveDirection) {
      NOCLIP.set(direction);
      entity.move(MoverType.PISTON, new Vec3(progress * moveDirection.getStepX(), progress * moveDirection.getStepY(), progress * moveDirection.getStepZ()));
      NOCLIP.set(null);
   }

   private static void moveStuckEntities(Level level, BlockPos pos, float progress, ReinforcedPistonMovingBlockEntity be) {
      if (be.isStickyForEntities()) {
         Direction direction = be.getMovementDirection();
         if (direction.getAxis().isHorizontal()) {
            double collisionShapeTop = be.movedState.getCollisionShape(level, pos).max(Axis.Y);
            AABB aabb = moveByPositionAndProgress(pos, new AABB(0.0, collisionShapeTop, 0.0, 1.0, 1.5000000999999998, 1.0), be);
            double progressChange = progress - be.progress;

            for (Entity entity : level.getEntities((Entity)null, aabb, entityx -> matchesStickyCriteria(aabb, entityx))) {
               moveEntityByPiston(direction, entity, progressChange, direction);
            }
         }
      }
   }

   private static boolean matchesStickyCriteria(AABB shape, Entity entity) {
      return entity.getPistonPushReaction() == PushReaction.NORMAL
         && entity.onGround()
         && entity.getX() >= shape.minX
         && entity.getX() <= shape.maxX
         && entity.getZ() >= shape.minZ
         && entity.getZ() <= shape.maxZ;
   }

   private boolean isStickyForEntities() {
      return this.movedState.is(Blocks.HONEY_BLOCK);
   }

   public Direction getMovementDirection() {
      return this.extending ? this.direction : this.direction.getOpposite();
   }

   private static double getMovement(AABB headShape, Direction direction, AABB facing) {
      return switch (direction) {
         case EAST -> headShape.maxX - facing.minX;
         case WEST -> facing.maxX - headShape.minX;
         case DOWN -> facing.maxY - headShape.minY;
         case SOUTH -> headShape.maxZ - facing.minZ;
         case NORTH -> facing.maxZ - headShape.minZ;
         default -> headShape.maxY - facing.minY;
      };
   }

   private static AABB moveByPositionAndProgress(BlockPos pos, AABB boundingBox, ReinforcedPistonMovingBlockEntity be) {
      double extendedProgress = be.getExtendedProgress(be.progress);
      return boundingBox.move(
         pos.getX() + extendedProgress * be.direction.getStepX(),
         pos.getY() + extendedProgress * be.direction.getStepY(),
         pos.getZ() + extendedProgress * be.direction.getStepZ()
      );
   }

   private static void fixEntityWithinPistonBase(BlockPos pos, Entity entity, Direction pushDirection, double progress) {
      AABB entityBoundingBox = entity.getBoundingBox();
      AABB pistonBoundingBox = Shapes.block().bounds().move(pos);
      if (entityBoundingBox.intersects(pistonBoundingBox)) {
         Direction direction = pushDirection.getOpposite();
         double d0 = getMovement(pistonBoundingBox, direction, entityBoundingBox) + 0.01;
         double d1 = getMovement(pistonBoundingBox, direction, entityBoundingBox.intersect(pistonBoundingBox)) + 0.01;
         if (Math.abs(d0 - d1) < 0.01) {
            d0 = Math.min(d0, progress) + 0.01;
            moveEntityByPiston(pushDirection, entity, d0, direction);
         }
      }
   }

   public BlockState getMovedState() {
      return this.movedState;
   }

   public void finalTick() {
      if (this.level != null && (this.lastProgress < 1.0F || this.level.isClientSide)) {
         this.progress = 1.0F;
         this.lastProgress = this.progress;
         this.level.removeBlockEntity(this.worldPosition);
         this.setRemoved();
         if (this.level.getBlockState(this.worldPosition).is((Block)SCContent.REINFORCED_MOVING_PISTON.get())) {
            BlockState pushedState;
            if (this.isSourcePiston) {
               pushedState = Blocks.AIR.defaultBlockState();
            } else {
               pushedState = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
            }

            if (this.movedBlockEntityTag != null) {
               BlockEntity be = pushedState.hasBlockEntity() ? ((EntityBlock)pushedState.getBlock()).newBlockEntity(this.worldPosition, pushedState) : null;
               if (be != null) {
                  be.blockState = this.getBlockState();
                  be.loadWithComponents(this.movedBlockEntityTag, this.level.registryAccess());
                  this.level.setBlockEntity(be);
                  if (be instanceof IModuleInventory moduleInv) {
                     moduleInv.getInsertedModules().forEach(type -> {
                        if (moduleInv.isModuleEnabled(type)) {
                           moduleInv.onModuleInserted(moduleInv.getModule(type), type, true);
                        } else {
                           moduleInv.onModuleRemoved(moduleInv.getModule(type), type, true);
                        }
                     });
                  }
               }
            }

            this.level.setBlock(this.worldPosition, pushedState, 3);
            this.level.neighborChanged(this.worldPosition, pushedState.getBlock(), this.worldPosition);
         }
      }
   }

   public static void tick(Level level, BlockPos pos, BlockState state, ReinforcedPistonMovingBlockEntity be) {
      be.lastTicked = level.getGameTime();
      be.lastProgress = be.progress;
      if (be.lastProgress >= 1.0F) {
         if (level.isClientSide && be.deathTicks < 5) {
            be.deathTicks++;
         } else {
            level.removeBlockEntity(pos);
            be.setRemoved();
            if (be.movedState != null && level.getBlockState(pos).is((Block)SCContent.REINFORCED_MOVING_PISTON.get())) {
               BlockState pushedState = Block.updateFromNeighbourShapes(be.movedState, level, pos);
               if (pushedState.isAir()) {
                  level.setBlock(pos, be.movedState, 84);
                  Block.updateOrDestroy(be.movedState, pushedState, level, pos, 3);
               } else {
                  if (pushedState.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)pushedState.getValue(BlockStateProperties.WATERLOGGED)) {
                     pushedState = (BlockState)pushedState.setValue(BlockStateProperties.WATERLOGGED, false);
                  }

                  if (be.movedBlockEntityTag != null) {
                     BlockEntity storedBe = pushedState.hasBlockEntity()
                        ? ((EntityBlock)pushedState.getBlock()).newBlockEntity(be.worldPosition, pushedState)
                        : null;
                     if (storedBe != null) {
                        storedBe.blockState = be.getBlockState();
                        storedBe.loadWithComponents(be.movedBlockEntityTag, level.registryAccess());
                        level.setBlockEntity(storedBe);
                        if (storedBe instanceof IModuleInventory moduleInv) {
                           moduleInv.getInsertedModules().forEach(type -> {
                              if (moduleInv.isModuleEnabled(type)) {
                                 moduleInv.onModuleInserted(moduleInv.getModule(type), type, true);
                              } else {
                                 moduleInv.onModuleRemoved(moduleInv.getModule(type), type, true);
                              }
                           });
                        }
                     }
                  }

                  level.setBlock(pos, pushedState, 67);
                  level.neighborChanged(pos, pushedState.getBlock(), pos);
               }
            }
         }
      } else {
         float f = be.progress + 0.5F;
         moveCollidedEntities(level, pos, f, be);
         moveStuckEntities(level, pos, f, be);
         be.progress = f;
         if (be.progress >= 1.0F) {
            be.progress = 1.0F;
         }
      }
   }

   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      HolderGetter<Block> holderGetter = (HolderGetter<Block>)(this.level != null
         ? this.level.holderLookup(Registries.BLOCK)
         : BuiltInRegistries.BLOCK.asLookup());
      this.movedState = NbtUtils.readBlockState(holderGetter, tag.getCompound("blockState"));
      this.direction = Direction.from3DDataValue(tag.getInt("facing"));
      this.progress = tag.getFloat("progress");
      this.lastProgress = this.progress;
      this.extending = tag.getBoolean("extending");
      this.isSourcePiston = tag.getBoolean("source");
      this.movedBlockEntityTag = (CompoundTag)tag.get("movedBlockEntityTag");
      this.owner.load(tag);
   }

   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.put("blockState", NbtUtils.writeBlockState(this.movedState));
      tag.putInt("facing", this.direction.get3DDataValue());
      tag.putFloat("progress", this.lastProgress);
      tag.putBoolean("extending", this.extending);
      tag.putBoolean("source", this.isSourcePiston);
      if (this.movedBlockEntityTag != null) {
         tag.put("movedBlockEntityTag", this.movedBlockEntityTag);
      }

      if (this.owner != null) {
         this.owner.save(tag, this.needsValidation());
      }
   }

   public VoxelShape getCollisionShape(BlockGetter level, BlockPos pos) {
      VoxelShape shape;
      if (!this.extending && this.isSourcePiston) {
         shape = ((BlockState)this.movedState.setValue(PistonBaseBlock.EXTENDED, true)).getCollisionShape(level, pos);
      } else {
         shape = Shapes.empty();
      }

      if (this.progress < 1.0 && NOCLIP.get() == this.getMovementDirection()) {
         return shape;
      }

      BlockState state;
      if (this.isSourcePiston()) {
         state = (BlockState)((BlockState)((ReinforcedPistonHeadBlock)SCContent.REINFORCED_PISTON_HEAD.get())
               .defaultBlockState()
               .setValue(DirectionalBlock.FACING, this.direction))
            .setValue(PistonHeadBlock.SHORT, this.extending != 1.0F - this.progress < 4.0F);
      } else {
         state = this.movedState;
      }

      float extendedProgress = this.getExtendedProgress(this.progress);
      double x = this.direction.getStepX() * extendedProgress;
      double y = this.direction.getStepY() * extendedProgress;
      double z = this.direction.getStepZ() * extendedProgress;
      return Shapes.or(shape, state.getCollisionShape(level, pos).move(x, y, z));
   }

   @Override
   public Owner getOwner() {
      return this.owner;
   }

   @Override
   public void setOwner(String uuid, String name) {
      this.owner.set(uuid, name);
      this.setChanged();
   }

   public long getLastTicked() {
      return this.lastTicked;
   }
}
