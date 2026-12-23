package net.mehvahdjukaar.supplementaries.common.utils;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.integration.TFCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockUtil {
   public static Optional<Direction> tryRotatingBlockAndConnected(
      Direction face, boolean ccw, BlockPos targetPos, Level level, Vec3 hit, @Nullable Player player
   ) {
      BlockState state = level.getBlockState(targetPos);
      if (state.getBlock() instanceof IRotatable rotatable) {
         return rotatable.rotateOverAxis(state, level, targetPos, ccw ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90, face, hit);
      } else {
         Optional<Direction> special = tryRotatingSpecial(face, ccw, targetPos, level, state, hit);
         if (special.isPresent()) {
            return special;
         }

         Optional<Direction> ret = tryRotatingBlock(face, ccw, targetPos, level, state, hit, player);
         if (ret.isEmpty()) {
            ret = tryRotatingBlock(Direction.UP, ccw, targetPos, level, level.getBlockState(targetPos), hit, player);
         }

         return ret;
      }
   }

   public static Optional<Direction> tryRotatingBlock(Direction face, boolean ccw, BlockPos targetPos, Level level, Vec3 hit, @Nullable Player player) {
      return tryRotatingBlock(face, ccw, targetPos, level, level.getBlockState(targetPos), hit, player);
   }

   public static Optional<Direction> tryRotatingBlock(
      Direction dir, boolean ccw, BlockPos targetPos, Level level, BlockState state, Vec3 hit, @Nullable Player player
   ) {
      if (!level.isClientSide
         && CommonConfigs.Redstone.TURN_TABLE_SHUFFLE.get()
         && dir.getAxis() != Axis.Y
         && state.hasProperty(BarrelBlock.FACING)
         && !state.is(ModTags.TURN_TABLE_CANT_SHUFFLE)
         && level.getBlockEntity(targetPos) instanceof Container c) {
         shuffleContainerContent(c, level);
      }

      if (state.getBlock() instanceof IRotatable rotatable) {
         return rotatable.rotateOverAxis(state, level, targetPos, ccw ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90, dir, hit);
      } else {
         Optional<BlockState> optional = getRotatedState(dir, ccw, targetPos, level, state, player);
         if (optional.isPresent()) {
            BlockState rotated = optional.get();
            if (rotated.canSurvive(level, targetPos)) {
               rotated = Block.updateFromNeighbourShapes(rotated, level, targetPos);
               if (rotated != state) {
                  if (level instanceof ServerLevel) {
                     level.setBlock(targetPos, rotated, 11);
                     level.neighborChanged(rotated, targetPos, rotated.getBlock(), targetPos, false);
                  }

                  return Optional.of(dir);
               }
            }
         }

         return Optional.empty();
      }
   }

   public static Optional<BlockState> getRotatedState(Direction dir, boolean ccw, BlockPos targetPos, Level level, BlockState state, @Nullable Player player) {
      if (isRotationBlacklisted(state, player)) {
         return Optional.empty();
      }

      Rotation rot = ccw ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
      Block block = state.getBlock();
      if (state.hasProperty(ModBlockProperties.FLIPPED)) {
         return Optional.of((BlockState)state.cycle(ModBlockProperties.FLIPPED));
      }

      if (dir.getAxis() == Axis.Y) {
         if (block == Blocks.CAKE) {
            Block dc = (Block)CompatObjects.DIRECTIONAL_CAKE.get();
            if (dc != null) {
               int bites = (Integer)state.getValue(CakeBlock.BITES);
               if (bites != 0) {
                  return Optional.of(ForgeHelper.rotateBlock((BlockState)dc.defaultBlockState().setValue(CakeBlock.BITES, bites), level, targetPos, rot));
               }
            }
         }

         BlockState rotated = ForgeHelper.rotateBlock(state, level, targetPos, rot);
         if (rotated == state) {
            rotated = rotateVerticalStandard(state, rotated, rot);
         }

         return Optional.of(rotated);
      } else {
         if (state.hasProperty(BlockStateProperties.ATTACH_FACE) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Optional<BlockState> res = getRotatedHorizontalFaceBlock(state, dir, ccw);
            if (res.isPresent()) {
               return res;
            }
         }

         if (state.hasProperty(BlockStateProperties.FACING)) {
            return Utils.getRotatedDirectionalBlock(state, dir, ccw);
         }

         if (state.hasProperty(BlockStateProperties.AXIS)) {
            Axis targetAxis = (Axis)state.getValue(BlockStateProperties.AXIS);
            Axis myAxis = dir.getAxis();
            if (myAxis == Axis.X) {
               return Optional.of((BlockState)state.setValue(BlockStateProperties.AXIS, targetAxis == Axis.Y ? Axis.Z : Axis.Y));
            }

            if (myAxis == Axis.Z) {
               return Optional.of((BlockState)state.setValue(BlockStateProperties.AXIS, targetAxis == Axis.Y ? Axis.X : Axis.Y));
            }
         }

         if (block instanceof StairBlock) {
            return getRotatedStairs(state, dir, ccw);
         }

         if (state.hasProperty(SlabBlock.TYPE)) {
            SlabType type = (SlabType)state.getValue(SlabBlock.TYPE);
            return type == SlabType.DOUBLE
               ? Optional.empty()
               : Optional.of((BlockState)state.setValue(SlabBlock.TYPE, type == SlabType.BOTTOM ? SlabType.TOP : SlabType.BOTTOM));
         }

         if (state.hasProperty(TrapDoorBlock.HALF)) {
            return Optional.of((BlockState)state.cycle(TrapDoorBlock.HALF));
         }

         if (CompatHandler.QUARK) {
            WoodType type = (WoodType)WoodTypeRegistry.INSTANCE.getBlockTypeOf(block);
            if (type != null) {
               Block verticalPlanks = type.getBlockOfThis("quark:vertical_planks");
               if (verticalPlanks != null) {
                  if (block == type.planks) {
                     return Optional.of(verticalPlanks.defaultBlockState());
                  }

                  if (block == verticalPlanks) {
                     return Optional.of(type.planks.defaultBlockState());
                  }
               }
            }
         }

         if (CompatHandler.TWILIGHTFOREST) {
            BlockState newState = TFCompat.tryRotateHollowLog(state, dir);
            if (newState != null) {
               return Optional.of(newState);
            }
         }

         return Optional.empty();
      }
   }

   private static BlockState rotateVerticalStandard(BlockState state, BlockState rotated, Rotation rot) {
      if (state.hasProperty(BlockStateProperties.FACING)) {
         rotated = (BlockState)state.setValue(BlockStateProperties.FACING, rot.rotate((Direction)state.getValue(BlockStateProperties.FACING)));
      } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
         rotated = (BlockState)state.setValue(
            BlockStateProperties.HORIZONTAL_FACING, rot.rotate((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
         );
      } else if (state.hasProperty(RotatedPillarBlock.AXIS)) {
         rotated = RotatedPillarBlock.rotatePillar(state, rot);
      } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         rotated = (BlockState)state.cycle(BlockStateProperties.HORIZONTAL_AXIS);
      }

      return rotated;
   }

   private static boolean isRotationBlacklisted(BlockState state, @Nullable Player player) {
      if (player != null && player.isCreative() && state.is(ModTags.ROTATION_CREATIVE_WHITELIST)) {
         return false;
      }

      if (!(state.getBlock() instanceof GameMasterBlock) || player != null && player.canUseGameMasterBlocks()) {
         if (state.getBlock() instanceof BedBlock) {
            return true;
         } else if (state.hasProperty(BlockStateProperties.CHEST_TYPE) && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) {
            return true;
         } else if (state.hasProperty(BlockStateProperties.EXTENDED) && (Boolean)state.getValue(BlockStateProperties.EXTENDED)) {
            return true;
         } else {
            return state.hasProperty(BlockStateProperties.SHORT) ? true : state.is(ModTags.ROTATION_BLACKLIST);
         }
      } else {
         return true;
      }
   }

   private static Optional<Direction> tryRotatingSpecial(Direction face, boolean ccw, BlockPos pos, Level level, BlockState state, Vec3 hit) {
      Block b = state.getBlock();
      Rotation rot = ccw ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
      if (state.hasProperty(BlockStateProperties.ROTATION_16)) {
         int r = (Integer)state.getValue(BlockStateProperties.ROTATION_16);
         r += ccw ? -1 : 1;
         if (r < 0) {
            r += 16;
         }

         r %= 16;
         level.setBlock(pos, (BlockState)state.setValue(BlockStateProperties.ROTATION_16, r), 2);
         return Optional.of(Direction.UP);
      } else {
         if (state.hasProperty(BlockStateProperties.SHORT) || state.hasProperty(PistonBaseBlock.EXTENDED) && state.hasProperty(PistonBaseBlock.FACING)) {
            Optional<Direction> opt = rotatePistonHead(state, pos, level, face, ccw);
            if (opt.isPresent()) {
               return opt;
            }
         }

         if (b instanceof BedBlock) {
            return rotateBedBlock(face, pos, level, state, rot);
         }

         if (b instanceof ChestBlock) {
            return rotateDoubleChest(face, pos, level, state, rot);
         }

         if (DoorBlock.isWoodenDoor(state)) {
         }

         return CompatHandler.QUARK && QuarkCompat.tryRotateStool(level, state, pos) ? Optional.of(face) : Optional.empty();
      }
   }

   public static void shuffleContainerContent(Container c, Level level) {
      int size = c.getContainerSize();
      boolean changed = false;

      for (int i = size - 1; i > 0; i--) {
         int j = level.random.nextInt(i + 1);
         if (i != j) {
            ItemStack firstItem = c.getItem(i);
            ItemStack secondItem = c.getItem(j);
            if (c.canTakeItem(c, i, firstItem) && c.canTakeItem(c, j, secondItem) && c.canPlaceItem(j, firstItem) && c.canPlaceItem(i, secondItem)) {
               c.setItem(i, secondItem);
               c.setItem(j, firstItem);
               changed = true;
            }
         }
      }

      if (changed) {
         c.setChanged();
      }
   }

   public static Optional<BlockState> getRotatedStairs(BlockState state, Direction axis, boolean ccw) {
      Direction facing = (Direction)state.getValue(StairBlock.FACING);
      if (facing.getAxis() == axis.getAxis()) {
         return Optional.empty();
      }

      boolean flipped = axis.getAxisDirection() == AxisDirection.POSITIVE ^ ccw;
      Half half = (Half)state.getValue(StairBlock.HALF);
      boolean top = half == Half.TOP;
      boolean positive = facing.getAxisDirection() == AxisDirection.POSITIVE;
      if (top ^ positive ^ flipped) {
         half = top ? Half.BOTTOM : Half.TOP;
      } else {
         facing = facing.getOpposite();
      }

      return Optional.of((BlockState)((BlockState)state.setValue(StairBlock.HALF, half)).setValue(StairBlock.FACING, facing));
   }

   public static Optional<BlockState> getRotatedHorizontalFaceBlock(BlockState original, Direction axis, boolean ccw) {
      Direction facingDir = (Direction)original.getValue(BlockStateProperties.HORIZONTAL_FACING);
      if (facingDir.getAxis() == axis.getAxis()) {
         return Optional.empty();
      }

      AttachFace face = (AttachFace)original.getValue(BlockStateProperties.ATTACH_FACE);

      return Optional.of(
         switch (face) {
            case FLOOR -> (BlockState)((BlockState)original.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL))
               .setValue(BlockStateProperties.HORIZONTAL_FACING, ccw ? axis.getClockWise() : axis.getCounterClockWise());
            case CEILING -> (BlockState)((BlockState)original.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL))
               .setValue(BlockStateProperties.HORIZONTAL_FACING, !ccw ? axis.getClockWise() : axis.getCounterClockWise());
            case WALL -> {
               ccw ^= axis.getAxisDirection() != AxisDirection.POSITIVE;
               yield (BlockState)original.setValue(
                  BlockStateProperties.ATTACH_FACE, facingDir.getAxisDirection() == AxisDirection.POSITIVE ^ ccw ? AttachFace.CEILING : AttachFace.FLOOR
               );
            }
            default -> throw new MatchException(null, null);
         }
      );
   }

   private static Optional<Direction> rotateDoubleChest(Direction face, BlockPos pos, Level level, BlockState state, Rotation rot) {
      if (state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
         BlockState newChest = ForgeHelper.rotateBlock(state, level, pos, rot);
         BlockPos oldPos = pos.relative(ChestBlock.getConnectedDirection(state));
         BlockPos targetPos = pos.relative(ChestBlock.getConnectedDirection(newChest));
         if (level.getBlockState(targetPos).canBeReplaced()) {
            BlockState connectedNewState = ForgeHelper.rotateBlock(level.getBlockState(oldPos), level, oldPos, rot);
            level.setBlock(targetPos, connectedNewState, 2);
            level.setBlock(pos, newChest, 2);
            BlockEntity tile = level.getBlockEntity(oldPos);
            if (tile != null) {
               CompoundTag tag = tile.saveWithoutMetadata(level.registryAccess());
               if (level.getBlockEntity(targetPos) instanceof ChestBlockEntity newChestTile) {
                  newChestTile.loadWithComponents(tag, level.registryAccess());
               }

               tile.setRemoved();
            }

            level.setBlockAndUpdate(oldPos, Blocks.AIR.defaultBlockState());
            return Optional.of(face);
         }
      }

      return Optional.empty();
   }

   public static Optional<Direction> rotatePistonHead(BlockState state, BlockPos pos, Level level, Direction face, boolean ccw) {
      Optional<BlockState> newBase = Utils.getRotatedDirectionalBlock(state, face, ccw);
      if (newBase.isEmpty()) {
         return Optional.empty();
      }

      BlockState newBaseState = newBase.get();
      BlockPos oldHeadPos;
      BlockState oldHead;
      BlockPos newHeadPos;
      if (state.hasProperty(PistonHeadBlock.SHORT)) {
         oldHeadPos = pos.relative(((Direction)state.getValue(PistonHeadBlock.FACING)).getOpposite());
         oldHead = level.getBlockState(oldHeadPos);
         if (!oldHead.hasProperty(PistonBaseBlock.EXTENDED)) {
            return Optional.empty();
         }

         newHeadPos = pos.relative(((Direction)newBaseState.getValue(PistonHeadBlock.FACING)).getOpposite());
      } else {
         if (!state.hasProperty(PistonBaseBlock.EXTENDED)) {
            return Optional.empty();
         }

         oldHeadPos = pos.relative((Direction)state.getValue(PistonHeadBlock.FACING));
         oldHead = level.getBlockState(oldHeadPos);
         if (!oldHead.hasProperty(PistonHeadBlock.SHORT)) {
            return Optional.empty();
         }

         newHeadPos = pos.relative((Direction)newBaseState.getValue(PistonBaseBlock.FACING));
      }

      if (level.getBlockState(newHeadPos).canBeReplaced()) {
         Optional<BlockState> rotatedHead = Utils.getRotatedDirectionalBlock(oldHead, face, ccw);
         if (rotatedHead.isPresent()) {
            level.setBlock(newHeadPos, rotatedHead.get(), 2);
            level.setBlock(pos, newBaseState, 2);
            level.removeBlock(oldHeadPos, false);
            return Optional.of(face);
         }
      }

      return Optional.empty();
   }

   @NotNull
   public static Optional<Direction> rotateBedBlock(Direction face, BlockPos pos, Level level, BlockState state, Rotation rot) {
      BlockState newBed = ForgeHelper.rotateBlock(state, level, pos, rot);
      BlockPos oldPos = pos.relative(getConnectedBedDirection(state));
      BlockPos targetPos = pos.relative(getConnectedBedDirection(newBed));
      if (level.getBlockState(targetPos).canBeReplaced()) {
         level.setBlock(targetPos, ForgeHelper.rotateBlock(level.getBlockState(oldPos), level, oldPos, rot), 2);
         level.setBlock(pos, newBed, 2);
         level.removeBlock(oldPos, false);
         return Optional.of(face);
      } else {
         return Optional.empty();
      }
   }

   public static Direction getConnectedBedDirection(BlockState bedState) {
      BedPart part = (BedPart)bedState.getValue(BedBlock.PART);
      Direction dir = (Direction)bedState.getValue(BedBlock.FACING);
      return part == BedPart.FOOT ? dir : dir.getOpposite();
   }

   @Nullable
   public static BlockEntity getBlockEntitySafely(BlockGetter world, BlockPos pos) {
      try {
         return world.getBlockEntity(pos);
      } catch (Exception e) {
         Supplementaries.LOGGER.error("Failed to access block entity at {}", pos, e);
         return null;
      }
   }
}
