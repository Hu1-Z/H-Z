package com.railwayteam.railways.content.buffer.headstock;

import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.util.AdventureUtils;
import com.railwayteam.railways.util.client.OcclusionTestLevel;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatSpecialCases;
import com.simibubi.create.content.decoration.copycat.WaterloggedCopycatBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatHeadstockBlock extends WaterloggedCopycatBlock implements BlockStateBlockItemGroup.GroupedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<HeadstockStyle> STYLE = HeadstockBlock.STYLE;
   public static final BooleanProperty UPSIDE_DOWN = HeadstockBlock.UPSIDE_DOWN;

   public CopycatHeadstockBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(STYLE, HeadstockStyle.BUFFER))
            .setValue(UPSIDE_DOWN, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING, STYLE, UPSIDE_DOWN}));
   }

   public boolean isAcceptedRegardless(BlockState material) {
      return CopycatSpecialCases.isBarsMaterial(material);
   }

   public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState state, Direction face, BlockPos fromPos, BlockPos toPos) {
      if (fromPos != null && toPos != null) {
         Direction facing = (Direction)state.getValue(FACING);
         BlockState toState = reader.getBlockState(toPos);
         BlockPos diff = fromPos.subtract(toPos);
         int coord = facing.getAxis().choose(diff.getX(), diff.getY(), diff.getZ());
         return !(toState.getBlock() instanceof CopycatHeadstockBlock)
            ? facing != face.getOpposite()
            : facing == ((Direction)toState.getValue(FACING)).getOpposite() && (coord == 0 || coord != facing.getAxisDirection().getStep());
      } else {
         return true;
      }
   }

   public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
      if (fromPos != null && toPos != null) {
         Direction facing = (Direction)state.getValue(FACING);
         BlockState toState = reader.getBlockState(toPos);
         if (toPos.equals(fromPos.relative(facing))) {
            return false;
         } else {
            BlockPos diff = fromPos.subtract(toPos);
            int coord = facing.getAxis().choose(diff.getX(), diff.getY(), diff.getZ());
            if (!(toState.getBlock() instanceof CopycatHeadstockBlock)) {
               return coord != -facing.getAxisDirection().getStep();
            } else {
               return isOccluded(state, toState, facing.getOpposite())
                  ? true
                  : ((BlockState)toState.setValue(WATERLOGGED, false)).setValue(STYLE, (HeadstockStyle)state.getValue(STYLE))
                        == state.setValue(WATERLOGGED, false)
                     && coord == 0;
            }
         }
      } else {
         return true;
      }
   }

   public boolean canFaceBeOccluded(BlockState state, Direction face) {
      return ((Direction)state.getValue(FACING)).getOpposite() == face;
   }

   public boolean shouldFaceAlwaysRender(BlockState state, Direction face) {
      return state.getValue(FACING) == face ? true : face.getAxis().isVertical() && face == Direction.DOWN ^ (Boolean)state.getValue(UPSIDE_DOWN);
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      pos = pos.immutable();
      BlockPos otherPos = pos.relative(dir);
      BlockState material = getMaterial(level, pos);
      BlockState otherMaterial = getMaterial(level, otherPos);
      if (material == null) {
         material = AllBlocks.COPYCAT_BASE.getDefaultState();
      }

      if (otherMaterial == null) {
         otherMaterial = AllBlocks.COPYCAT_BASE.getDefaultState();
      }

      if (state.is(this) == neighborState.is(this)) {
         if (CopycatSpecialCases.isBarsMaterial(material) && CopycatSpecialCases.isBarsMaterial(otherMaterial)) {
            return state.getValue(FACING) == neighborState.getValue(FACING) && state.getValue(UPSIDE_DOWN) == neighborState.getValue(UPSIDE_DOWN);
         }

         if (material.skipRendering(otherMaterial, dir.getOpposite())) {
            return isOccluded(state, neighborState, dir.getOpposite());
         }

         OcclusionTestLevel occlusionTestLevel = new OcclusionTestLevel(level);
         occlusionTestLevel.setBlock(pos, material);
         occlusionTestLevel.setBlock(otherPos, otherMaterial);
         if (material.isSolidRender(occlusionTestLevel, pos)
            && otherMaterial.isSolidRender(occlusionTestLevel, otherPos)
            && !Block.shouldRenderFace(otherMaterial, occlusionTestLevel, pos, dir.getOpposite(), otherPos)) {
            occlusionTestLevel.clear();
            return isOccluded(state, neighborState, dir.getOpposite());
         }

         occlusionTestLevel.clear();
      }

      return state.getValue(FACING) == dir.getOpposite() && material.skipRendering(neighborState, dir.getOpposite());
   }

   private static boolean isOccluded(BlockState state, BlockState other, Direction pDirection) {
      state = (BlockState)state.setValue(WATERLOGGED, false);
      other = (BlockState)other.setValue(WATERLOGGED, false);
      Direction facing = (Direction)state.getValue(FACING);
      if (facing.getOpposite() == other.getValue(FACING) && pDirection == facing) {
         return true;
      } else if (other.getValue(FACING) != facing) {
         return false;
      } else {
         return other.getValue(UPSIDE_DOWN) != state.getValue(UPSIDE_DOWN)
            ? false
            : pDirection.getAxis() != facing.getAxis() && pDirection.getAxis().isHorizontal();
      }
   }

   public BlockEntityType<? extends CopycatBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends CopycatBlockEntity>)CRBlockEntities.COPYCAT_HEADSTOCK.get();
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotate(state, mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      InteractionResult result = super.onWrenched(state, context);
      if (result.consumesAction()) {
         return result;
      }

      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Player player = context.getPlayer();
      if (world instanceof ServerLevel) {
         if (player != null && !player.isCreative()) {
            Block.getDrops(state, (ServerLevel)world, pos, world.getBlockEntity(pos), player, context.getItemInHand())
               .forEach(itemStack -> player.getInventory().placeItemBackInInventory(itemStack));
         }

         state.spawnAfterBreak((ServerLevel)world, pos, ItemStack.EMPTY, true);
         world.destroyBlock(pos, false);
         IWrenchable.playRemoveSound(world, pos);
      }

      return InteractionResult.SUCCESS;
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      InteractionResult result = this.IWrenchable$onWrenched(state, context);
      return result.consumesAction() ? result : super.onWrenched(state, context);
   }

   private InteractionResult IWrenchable$onWrenched(BlockState state, UseOnContext context) {
      Level world = context.getLevel();
      BlockState rotated = this.getRotatedBlockState(state, context.getClickedFace());
      if (rotated == state) {
         return InteractionResult.PASS;
      }

      if (!rotated.canSurvive(world, context.getClickedPos())) {
         return InteractionResult.PASS;
      }

      KineticBlockEntity.switchToBlockState(world, context.getClickedPos(), this.updateAfterWrenched(rotated, context));
      BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
      if (be instanceof GeneratingKineticBlockEntity) {
         ((GeneratingKineticBlockEntity)be).reActivateSource = true;
      }

      if (world.getBlockState(context.getClickedPos()) != state) {
         IWrenchable.playRotateSound(world, context.getClickedPos());
      }

      return InteractionResult.SUCCESS;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state != null) {
         if (context.getClickedFace().getAxis().isVertical()) {
            state = (BlockState)state.setValue(FACING, context.getHorizontalDirection().getOpposite());
         } else {
            state = (BlockState)state.setValue(FACING, context.getClickedFace());
            if (context.getClickLocation().y - context.getClickedPos().getY() < 0.5) {
               state = (BlockState)state.setValue(UPSIDE_DOWN, true);
            }
         }
      }

      return state;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return ((HeadstockBlock)CRBlocks.HEADSTOCK.get()).getShape(state, level, pos, context);
   }

   protected VoxelShape getHeadstockShape(BlockState state) {
      return CRShapes.HEADSTOCK_PLAIN.get((Direction)state.getValue(FACING));
   }

   protected ItemInteractionResult useItemOn(
      ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (AdventureUtils.isAdventure(pPlayer)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      InteractionResult result = this.onBlockEntityUse(
         pLevel,
         pPos,
         be -> be instanceof CopycatHeadstockBlockEntity copycatHeadstock
            ? copycatHeadstock.applyDyeIfValid(pPlayer.getItemInHand(pHand))
            : InteractionResult.PASS
      );
      return result.consumesAction() ? ItemInteractionResult.SUCCESS : super.useItemOn(pStack, pState, pLevel, pPos, pPlayer, pHand, pHit);
   }

   @OnlyIn(Dist.CLIENT)
   public static ItemColor wrappedItemColor() {
      return new CopycatHeadstockBlock.WrappedItemColor();
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return CRBlocks.COPYCAT_HEADSTOCK_GROUP.get((HeadstockStyle)state.getValue(STYLE)).asStack();
   }

   @OnlyIn(Dist.CLIENT)
   public static class WrappedItemColor implements ItemColor {
      public int getColor(ItemStack itemStack, int i) {
         return GrassColor.get(0.5, 1.0);
      }
   }
}
