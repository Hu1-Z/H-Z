package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlowerBoxBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FlowerBoxBlock extends WaterBlock implements EntityBlock {
   public static final IntegerProperty LIGHT_LEVEL = ModBlockProperties.LIGHT_LEVEL_0_15;
   public static final EnumProperty<AttachFace> ATTACHMENT = BlockStateProperties.ATTACH_FACE;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   protected static final VoxelShape SHAPE_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 6.0);
   protected static final VoxelShape SHAPE_NORTH = Block.box(0.0, 0.0, 10.0, 16.0, 6.0, 16.0);
   protected static final VoxelShape SHAPE_EAST = Block.box(0.0, 0.0, 0.0, 6.0, 6.0, 16.0);
   protected static final VoxelShape SHAPE_WEST = Block.box(10.0, 0.0, 0.0, 16.0, 6.0, 16.0);
   protected static final VoxelShape SHAPE_NORTH_FLOOR = Block.box(0.0, 0.0, 5.0, 16.0, 6.0, 11.0);
   protected static final VoxelShape SHAPE_WEST_FLOOR = Block.box(5.0, 0.0, 0.0, 11.0, 6.0, 16.0);

   public FlowerBoxBlock(Properties properties) {
      super(properties.lightLevel(s -> (Integer)s.getValue(LIGHT_LEVEL)));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(WATERLOGGED, false))
               .setValue(ATTACHMENT, AttachFace.WALL))
            .setValue(LIGHT_LEVEL, 0)
      );
   }

   private static int getIndex(BlockState state, BlockPos pos, BlockHitResult hit) {
      if (CommonConfigs.Building.FLOWER_BOX_SIMPLE_MODE.get()) {
         return 1;
      }

      Direction dir = (Direction)state.getValue(FACING);
      Vec3 v = hit.getLocation();
      v = v.subtract(pos.getX() - 1.0, 0.0, pos.getZ() - 1.0);
      int ind;
      if (dir.getAxis() == Axis.X) {
         double normalizedZ = Math.abs(v.z % 1.0);
         if (v.z >= 2.0) {
            ind = 2;
         } else {
            ind = (int)(normalizedZ / 0.3333333333333333);
         }

         if (dir.getStepX() < 0) {
            ind = 2 - ind;
         }
      } else {
         double normalizedX = Math.abs(v.x % 1.0);
         if (v.x >= 2.0) {
            ind = 2;
         } else {
            ind = (int)(normalizedX / 0.3333333333333333);
         }

         if (dir.getStepZ() > 0) {
            ind = 2 - ind;
         }
      }

      return ind;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag) && !CommonConfigs.Building.FLOWER_BOX_SIMPLE_MODE.get()) {
         tooltipComponents.add(Component.translatable("message.supplementaries.flower_box").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, ATTACHMENT, LIGHT_LEVEL});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction dir = context.getClickedFace();

      AttachFace attachface = switch (dir) {
         case UP -> AttachFace.FLOOR;
         case DOWN -> AttachFace.CEILING;
         default -> AttachFace.WALL;
      };
      BlockState blockstate = super.getStateForPlacement(context);
      return (BlockState)((BlockState)blockstate.setValue(ATTACHMENT, attachface))
         .setValue(FACING, dir.getAxis().isVertical() ? context.getHorizontalDirection().getOpposite() : dir);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if (!this.canSurvive(stateIn, worldIn, currentPos)) {
         return Blocks.AIR.defaultBlockState();
      }

      BlockState s = super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      if (stateIn.getValue(ATTACHMENT) == AttachFace.CEILING && facing == Direction.UP && !facingState.isSolid()) {
         s = (BlockState)s.setValue(ATTACHMENT, AttachFace.FLOOR);
      }

      return s;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.getBlockEntity(pos) instanceof FlowerBoxBlockTile tile) {
         int ind = getIndex(state, pos, hitResult);
         return tile.interactWithPlayerItem(player, hand, stack, ind);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new FlowerBoxBlockTile(pPos, pState);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      boolean wall = state.getValue(ATTACHMENT) == AttachFace.WALL;

      return switch ((Direction)state.getValue(FACING)) {
         case SOUTH -> wall ? SHAPE_SOUTH : SHAPE_NORTH_FLOOR;
         case EAST -> wall ? SHAPE_EAST : SHAPE_WEST_FLOOR;
         case WEST -> wall ? SHAPE_WEST : SHAPE_WEST_FLOOR;
         default -> wall ? SHAPE_NORTH : SHAPE_NORTH_FLOOR;
      };
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader world, BlockPos pos, Player player) {
      if (target instanceof BlockHitResult hit && hit.getDirection() == Direction.UP && world.getBlockEntity(pos) instanceof ItemDisplayTile tile) {
         ItemStack i = tile.getItem(getIndex(state, pos, hit));
         if (!i.isEmpty()) {
            return i;
         }
      }

      return super.getCloneItemStack(world, pos, state);
   }
}
