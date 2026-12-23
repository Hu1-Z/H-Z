package com.copycatsplus.copycats.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.model.ScaledBlockAndTintGetter;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.utility.BlockEntityUtils;
import com.copycatsplus.copycats.utility.BlockFaceUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import java.util.Optional;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.Tags.Items;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface ICopycatBlock extends IWrenchable, IStateType, TransformableBlock {
   @Nullable
   default ICopycatBlockEntity getCopycatBlockEntity(BlockGetter worldIn, BlockPos pos) {
      BlockEntity blockEntity = worldIn.getBlockEntity(pos);
      if (blockEntity == null) {
         return null;
      } else {
         return blockEntity instanceof ICopycatBlockEntity copycatBE ? copycatBE : null;
      }
   }

   default boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
      return true;
   }

   default boolean isCTEnabled(BlockState state, BlockAndTintGetter level, @Nullable BlockPos pos) {
      if (pos == null) {
         return false;
      } else if (level.getBlockEntity(pos) instanceof ICopycatBlockEntity fbe) {
         return !this.canToggleCT(state, level, pos) ? true : fbe.isCTEnabled();
      } else {
         return true;
      }
   }

   default InteractionResult toggleCT(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (player.isShiftKeyDown()) {
         if (!this.canToggleCT(state, level, pos)) {
            return InteractionResult.PASS;
         }

         if (level.getBlockEntity(pos) instanceof var fbe) {
            if (!this.canToggleCT(state, level, pos)) {
               return InteractionResult.PASS;
            }

            fbe.setCTEnabled(!fbe.isCTEnabled());
            BlockEntityUtils.redraw((BlockEntity)fbe);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   default InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      this.onWrenched(state, context);
      return super.onSneakWrenched(state, context);
   }

   default InteractionResult onWrenched(BlockState state, UseOnContext context) {
      ICopycatBlockEntity copycatBE = this.getCopycatBlockEntity(context.getLevel(), context.getClickedPos());
      if (copycatBE == null) {
         return InteractionResult.PASS;
      }

      ItemStack consumedItem = copycatBE.getConsumedItem();
      if (!copycatBE.hasCustomMaterial()) {
         return InteractionResult.PASS;
      }

      Player player = context.getPlayer();
      if (!player.isCreative()) {
         player.getInventory().placeItemBackInInventory(consumedItem);
      }

      context.getLevel().levelEvent(2001, context.getClickedPos(), Block.getId(getMaterial(context.getLevel(), context.getClickedPos())));
      copycatBE.setMaterial(AllBlocks.COPYCAT_BASE.getDefaultState());
      copycatBE.setConsumedItem(ItemStack.EMPTY);
      return InteractionResult.SUCCESS;
   }

   @Nullable
   default BlockState getAcceptedBlockState(Level pLevel, BlockPos pPos, ItemStack item, Direction face) {
      if (item.getItem() instanceof BlockItem bi) {
         Block block = bi.getBlock();
         if (block instanceof ICopycatBlock) {
            return null;
         }

         BlockState appliedState = block.defaultBlockState();
         boolean hardCodedAllow = this.isAcceptedRegardless(appliedState);
         if (!AllBlockTags.COPYCAT_ALLOW.matches(block) && !hardCodedAllow) {
            if (AllBlockTags.COPYCAT_DENY.matches(block)) {
               return null;
            }

            if (block instanceof EntityBlock) {
               return null;
            }

            if (block instanceof StairBlock) {
               return null;
            }

            if (pLevel != null) {
               VoxelShape shape = appliedState.getShape(pLevel, pPos);
               if (shape.isEmpty() || !shape.bounds().equals(Shapes.block().bounds())) {
                  return null;
               }

               VoxelShape collisionShape = appliedState.getCollisionShape(pLevel, pPos);
               if (collisionShape.isEmpty()) {
                  return null;
               }
            }
         }

         if (face != null) {
            Axis axis = face.getAxis();
            if (appliedState.hasProperty(BlockStateProperties.FACING)) {
               appliedState = (BlockState)appliedState.setValue(BlockStateProperties.FACING, face);
            }

            if (appliedState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && axis != Axis.Y) {
               appliedState = (BlockState)appliedState.setValue(BlockStateProperties.HORIZONTAL_FACING, face);
            }

            if (appliedState.hasProperty(BlockStateProperties.AXIS)) {
               appliedState = (BlockState)appliedState.setValue(BlockStateProperties.AXIS, axis);
            }

            if (appliedState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS) && axis != Axis.Y) {
               appliedState = (BlockState)appliedState.setValue(BlockStateProperties.HORIZONTAL_AXIS, axis);
            }
         }

         return appliedState;
      } else {
         return null;
      }
   }

   default boolean isAcceptedRegardless(BlockState material) {
      return false;
   }

   default BlockState prepareMaterial(
      Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer, InteractionHand pHand, BlockHitResult pHit, BlockState material
   ) {
      return material;
   }

   default InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return this.toggleCT(state, level, pos, player, hitResult);
   }

   default ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(Items.TOOLS_WRENCH)) {
         InteractionResult result = ((WrenchItem)AllItems.WRENCH.get()).useOn(new UseOnContext(player, hand, hitResult));
         if (result.indicateItemUse()) {
            player.swing(hand);
         }

         if (result.consumesAction()) {
            return ItemInteractionResult.SUCCESS;
         }
      }

      if (player != null && player.mayBuild()) {
         Direction face = hitResult.getDirection();
         BlockState materialIn = this.getAcceptedBlockState(level, pos, stack, face);
         if (materialIn != null) {
            materialIn = this.prepareMaterial(level, pos, state, player, hand, hitResult, materialIn);
         }

         if (materialIn == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         BlockState material = materialIn;
         ICopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
         if (copycatBE == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         if (copycatBE.getMaterial().is(material.getBlock())) {
            if (!copycatBE.cycleMaterial()) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            copycatBE.getLevel().playSound(null, copycatBE.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
            return ItemInteractionResult.SUCCESS;
         } else {
            if (copycatBE.hasCustomMaterial()) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            if (level.isClientSide()) {
               return ItemInteractionResult.SUCCESS;
            }

            copycatBE.setMaterial(material);
            copycatBE.setConsumedItem(stack);
            copycatBE.getLevel().playSound(null, copycatBE.getBlockPos(), material.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.75F);
            if (player.isCreative()) {
               return ItemInteractionResult.SUCCESS;
            }

            stack.shrink(1);
            if (stack.isEmpty()) {
               player.setItemInHand(hand, ItemStack.EMPTY);
            }

            return ItemInteractionResult.SUCCESS;
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   default void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      if (placer != null) {
         ItemStack offhandItem = placer.getItemInHand(InteractionHand.OFF_HAND);
         BlockState appliedState = this.getAcceptedBlockState(worldIn, pos, offhandItem, Direction.orderedByNearest(placer)[0]);
         if (appliedState != null) {
            ICopycatBlockEntity copycatBE = this.getCopycatBlockEntity(worldIn, pos);
            if (copycatBE != null) {
               if (!copycatBE.hasCustomMaterial()) {
                  copycatBE.setMaterial(appliedState);
                  copycatBE.setConsumedItem(offhandItem);
                  if (!(placer instanceof Player player && player.isCreative())) {
                     offhandItem.shrink(1);
                     if (offhandItem.isEmpty()) {
                        placer.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                     }

                     BlockEntityUtils.redraw((BlockEntity)copycatBE);
                  }
               }
            }
         }
      }
   }

   default void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving, ICopycatBlock.OnRemoveHandler handler) {
      if (state.hasBlockEntity() && state.getBlock() != newState.getBlock()) {
         if (!isMoving) {
            ICopycatBlockEntity copycatBE = this.getCopycatBlockEntity(world, pos);
            if (copycatBE != null) {
               Block.popResource(world, pos, copycatBE.getConsumedItem());
            }
         }

         handler.handle(state, world, pos, newState, isMoving);
         world.removeBlockEntity(pos);
      }
   }

   default BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative()) {
         ICopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
         if (copycatBE != null) {
            copycatBE.setConsumedItem(ItemStack.EMPTY);
         }
      }

      return state;
   }

   static BlockState getAppearance(
      ICopycatBlock block,
      BlockState state,
      BlockAndTintGetter level,
      BlockPos pos,
      Direction side,
      @Nullable BlockState queryState,
      @Nullable BlockPos queryPos
   ) {
      if (block.isIgnoredConnectivitySide(level, state, side, pos, queryPos, queryState)) {
         return state;
      }

      BlockState material = getMaterial(level, pos);
      return material.is(Blocks.AIR) ? AllBlocks.COPYCAT_BASE.getDefaultState() : material;
   }

   static BlockState getMaterial(BlockGetter reader, BlockPos targetPos) {
      return reader.getBlockEntity(targetPos) instanceof ICopycatBlockEntity cbe ? cbe.getMaterial() : Blocks.AIR.defaultBlockState();
   }

   static ItemRequirement getRequiredItemsForLayer(BlockState state, IntegerProperty property) {
      int count = (Integer)state.getValue(property);
      return count == 0
         ? ItemRequirement.NONE
         : new ItemRequirement(
            IntStream.range(0, count).mapToObj($ -> new StackRequirement(new ItemStack(state.getBlock().asItem()), ItemUseType.CONSUME)).toList()
         );
   }

   @NotNull
   default BlockState rotate(@NotNull BlockState pState, Rotation pRot) {
      return this.transform(pState, new StructureTransform(BlockPos.ZERO, Axis.Y, pRot, Mirror.NONE));
   }

   default BlockState mirror(BlockState pState, Mirror pMirror) {
      return this.transform(pState, new StructureTransform(BlockPos.ZERO, null, Rotation.NONE, pMirror));
   }

   default BlockState transform(BlockState state, StructureTransform transform) {
      Axis rotationAxis = transform.rotationAxis;
      Rotation rotation = transform.rotation;
      Mirror mirror = transform.mirror;
      Block block = state.getBlock();
      if (mirror != null) {
         state = state.mirror(mirror);
      }

      if (rotationAxis == Axis.Y) {
         if (block instanceof BellBlock) {
            if (state.getValue(BlockStateProperties.BELL_ATTACHMENT) == BellAttachType.DOUBLE_WALL) {
               state = (BlockState)state.setValue(BlockStateProperties.BELL_ATTACHMENT, BellAttachType.SINGLE_WALL);
            }

            return (BlockState)state.setValue(BellBlock.FACING, rotation.rotate((Direction)state.getValue(BellBlock.FACING)));
         } else {
            return state.rotate(rotation);
         }
      } else if (block instanceof FaceAttachedHorizontalDirectionalBlock) {
         DirectionProperty facingProperty = FaceAttachedHorizontalDirectionalBlock.FACING;
         EnumProperty<AttachFace> faceProperty = FaceAttachedHorizontalDirectionalBlock.FACE;
         Direction stateFacing = (Direction)state.getValue(facingProperty);
         AttachFace stateFace = (AttachFace)state.getValue(faceProperty);
         boolean z = rotationAxis == Axis.Z;
         Direction forcedAxis = z ? Direction.WEST : Direction.SOUTH;
         if (stateFacing.getAxis() == rotationAxis && stateFace == AttachFace.WALL) {
            return state;
         }

         for (int i = 0; i < rotation.ordinal(); i++) {
            stateFace = (AttachFace)state.getValue(faceProperty);
            stateFacing = (Direction)state.getValue(facingProperty);
            boolean b = state.getValue(faceProperty) == AttachFace.CEILING;
            state = (BlockState)state.setValue(facingProperty, b ? forcedAxis : forcedAxis.getOpposite());
            if (stateFace != AttachFace.WALL) {
               state = (BlockState)state.setValue(faceProperty, AttachFace.WALL);
            } else if (stateFacing.getAxisDirection() == (z ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE)) {
               state = (BlockState)state.setValue(faceProperty, AttachFace.FLOOR);
            } else {
               state = (BlockState)state.setValue(faceProperty, AttachFace.CEILING);
            }
         }

         return state;
      } else {
         boolean halfTurn = rotation == Rotation.CLOCKWISE_180;
         if (!(block instanceof StairBlock)) {
            if (state.hasProperty(BlockStateProperties.FACING)) {
               state = (BlockState)state.setValue(BlockStateProperties.FACING, transform.rotateFacing((Direction)state.getValue(BlockStateProperties.FACING)));
            } else if (state.hasProperty(BlockStateProperties.AXIS)) {
               state = (BlockState)state.setValue(BlockStateProperties.AXIS, transform.rotateAxis((Axis)state.getValue(BlockStateProperties.AXIS)));
            } else if (halfTurn) {
               if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                  Direction stateFacing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                  if (stateFacing.getAxis() == rotationAxis) {
                     return state;
                  }
               }

               state = state.rotate(rotation);
               if (state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
                  state = (BlockState)state.setValue(SlabBlock.TYPE, state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM ? SlabType.TOP : SlabType.BOTTOM);
               }
            }

            return state;
         } else {
            if (((Direction)state.getValue(StairBlock.FACING)).getAxis() != rotationAxis) {
               for (int i = 0; i < rotation.ordinal(); i++) {
                  Direction direction = (Direction)state.getValue(StairBlock.FACING);
                  Half half = (Half)state.getValue(StairBlock.HALF);
                  if (direction.getAxisDirection() == AxisDirection.POSITIVE ^ half == Half.BOTTOM ^ direction.getAxis() == Axis.Z) {
                     state = (BlockState)state.cycle(StairBlock.HALF);
                  } else {
                     state = (BlockState)state.setValue(StairBlock.FACING, direction.getOpposite());
                  }
               }
            } else if (halfTurn) {
               state = (BlockState)state.cycle(StairBlock.HALF);
            }

            return state;
         }
      }
   }

   default boolean isIgnoredConnectivitySide(
      BlockAndTintGetter reader, BlockState fromState, Direction face, BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState
   ) {
      if (CopycatExternalContext.isForBlockingLogic()) {
         return false;
      }

      if (toPos == null) {
         return true;
      }

      toState = reader.getBlockState(toPos);
      return !this.checkConnection(reader, toPos, fromPos, toState);
   }

   default boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState fromState) {
      BlockState toState = reader.getBlockState(toPos);
      return toState.getBlock() instanceof ICopycatBlock ? true : this.checkConnection(reader, fromPos, toPos, fromState);
   }

   default boolean checkConnection(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState fromState) {
      Vec3i diff = toPos.subtract(fromPos);
      if (diff.equals(Vec3i.ZERO)) {
         return true;
      }

      Direction facing = Direction.fromDelta(diff.getX(), diff.getY(), diff.getZ());
      BlockState toState = reader.getBlockState(toPos);
      if (facing != null) {
         return BlockFaceUtils.faceMatch(reader, fromState, fromPos, toState, toPos, facing);
      }

      if (diff.getX() != 0 && diff.getY() != 0 && diff.getZ() != 0) {
         return true;
      }

      for (Axis axis : Iterate.axes) {
         if (diff.get(axis) != 0) {
            Vec3i axisDiff = Vec3i.ZERO;
            axisDiff = axisDiff.relative(axis, diff.get(axis));
            BlockPos midPos = fromPos.offset(axisDiff);
            BlockState midState = reader.getBlockState(midPos);
            Vec3i remainingDiff = diff.subtract(axisDiff);
            Direction remainingFacing = Direction.fromDelta(remainingDiff.getX(), remainingDiff.getY(), remainingDiff.getZ());
            if (!BlockFaceUtils.faceMatch(reader, midState, midPos, toState, toPos, remainingFacing)) {
               return false;
            }
         }
      }

      return true;
   }

   default boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
      BlockState material = getMaterial(level, pos);
      return AllBlocks.COPYCAT_BASE.has(material) ? false : material.canOcclude();
   }

   default Optional<Boolean> shapeCanOccludeNeighbor(BlockGetter level, BlockPos pos, BlockState state, BlockPos neighborPos, Direction dir) {
      return Optional.empty();
   }

   static boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      BlockPos toPos = pos.relative(dir);
      if (level instanceof ScaledBlockAndTintGetter scaledLevel && state.getBlock() instanceof IMultiStateCopycatBlock) {
         CopycatExternalContext.setPropertyForAppearance(scaledLevel.getPropertyForRender(state, pos));
      } else {
         CopycatExternalContext.setPropertyForAppearance(null);
      }

      if (BlockFaceUtils.canOcclude(level, neighborState, toPos, state, pos, dir.getOpposite())) {
         BlockState material = state.getBlock() instanceof IMultiStateCopycatBlock
            ? IMultiStateCopycatBlock.getMaterial(level, pos, CopycatExternalContext.getPropertyForAppearance())
            : (state.getBlock() instanceof ICopycatBlock ? getMaterial(level, pos) : state);
         BlockState neighborMaterial = neighborState.getBlock() instanceof IMultiStateCopycatBlock && level instanceof ScaledBlockAndTintGetter scaledLevel
            ? IMultiStateCopycatBlock.getMaterial(level, toPos, scaledLevel.getPropertyForRender(neighborState, toPos))
            : (neighborState.getBlock() instanceof ICopycatBlock ? getMaterial(level, toPos) : neighborState);
         return material.skipRendering(neighborMaterial, dir.getOpposite());
      } else {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static BlockColor wrappedColor() {
      return new ICopycatBlock.WrappedBlockColor();
   }

   @FunctionalInterface
   interface OnRemoveHandler {
      void handle(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5);
   }

   @OnlyIn(Dist.CLIENT)
   class WrappedBlockColor implements BlockColor {
      public int getColor(BlockState pState, @Nullable BlockAndTintGetter pLevel, @Nullable BlockPos pPos, int pTintIndex) {
         return pLevel != null && pPos != null
            ? Minecraft.getInstance().getBlockColors().getColor(ICopycatBlock.getMaterial(pLevel, pPos), pLevel, pPos, pTintIndex)
            : GrassColor.getDefaultColor();
      }
   }
}
