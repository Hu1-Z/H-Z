package org.teacon.xkdeco.block;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import snownee.kiwi.block.IKiwiBlock;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class MimicWallBlock extends WallBlock implements IKiwiBlock {
   private static final VoxelShape NORTH_TEST = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 9.0);
   private static final VoxelShape SOUTH_TEST = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 16.0);
   private static final VoxelShape WEST_TEST = Block.box(0.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   private static final VoxelShape EAST_TEST = Block.box(7.0, 0.0, 7.0, 16.0, 16.0, 9.0);
   public static final String ID_TEMPLATE = "mimic/%s/%s";
   private final WallBlock wall;
   private final Cache<BlockState, BlockState> delegateLookup = CacheBuilder.newBuilder().expireAfterAccess(3L, TimeUnit.MINUTES).build();

   public static String toMimicId(ResourceLocation original) {
      return "mimic/%s/%s".formatted(original.getNamespace(), original.getPath());
   }

   public MimicWallBlock(WallBlock wallDelegate) {
      super(Properties.ofFullCopy(wallDelegate));
      this.wall = wallDelegate;
   }

   public WallBlock getWallDelegate() {
      return this.wall;
   }

   public Optional<Block> connectsTo(BlockState pState) {
      if (pState.is(BlockTags.WALLS)) {
         Block block = pState.getBlock();
         if (!(block instanceof MimicWallBlock)) {
            return Optional.of(block);
         }
      }

      return Optional.empty();
   }

   private WallSide makeWallState(boolean connectedTo, VoxelShape aboveShape, VoxelShape connectedToShape) {
      if (!connectedTo) {
         return WallSide.NONE;
      } else {
         return Shapes.joinIsNotEmpty(connectedToShape, aboveShape, BooleanOp.ONLY_FIRST) ? WallSide.LOW : WallSide.TALL;
      }
   }

   private BlockState updateSides(BlockPos pos, VoxelShape aboveShape, BlockState blockState, LevelAccessor level) {
      Optional<Block> northWall = this.connectsTo(level.getBlockState(pos.north()));
      Optional<Block> eastWall = this.connectsTo(level.getBlockState(pos.east()));
      Optional<Block> southWall = this.connectsTo(level.getBlockState(pos.south()));
      Optional<Block> westWall = this.connectsTo(level.getBlockState(pos.west()));
      return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(
                  NORTH_WALL, this.makeWallState(northWall.isPresent(), aboveShape, NORTH_TEST)
               ))
               .setValue(EAST_WALL, this.makeWallState(eastWall.isPresent(), aboveShape, EAST_TEST)))
            .setValue(SOUTH_WALL, this.makeWallState(southWall.isPresent(), aboveShape, SOUTH_TEST)))
         .setValue(WEST_WALL, this.makeWallState(westWall.isPresent(), aboveShape, WEST_TEST));
   }

   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      BlockPos pos = pContext.getClickedPos();
      BlockPos abovePos = pos.above();
      BlockState aboveBlockState = pContext.getLevel().getBlockState(abovePos);
      VoxelShape aboveShape = aboveBlockState.getCollisionShape(pContext.getLevel(), abovePos).getFaceShape(Direction.DOWN);
      FluidState fluidState = pContext.getLevel().getFluidState(pos);
      BlockState blockState = (BlockState)this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
      return (BlockState)this.updateSides(pos, aboveShape, blockState, pContext.getLevel()).setValue(UP, true);
   }

   public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
      if (pFacing != Direction.DOWN) {
         BlockPos abovePos = pCurrentPos.above();
         BlockState aboveBlockState = pLevel.getBlockState(abovePos);
         VoxelShape aboveShape = aboveBlockState.getCollisionShape(pLevel, abovePos).getFaceShape(Direction.DOWN);
         return this.updateSides(pCurrentPos, aboveShape, pState, pLevel);
      } else {
         return pState;
      }
   }

   public String getDescriptionId() {
      return this.wall.getDescriptionId();
   }

   public MutableComponent getName() {
      return Component.translatable("block.xkdeco.mimic_wall", new Object[]{this.wall.getName()});
   }

   public MutableComponent getName(ItemStack stack) {
      return this.getName();
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      try {
         return this.lookupDelegate(state).getShape(level, pos, context);
      } catch (Exception var6) {
         return super.getShape(state, level, pos, context);
      }
   }

   protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      try {
         return this.lookupDelegate(state).getVisualShape(level, pos, context);
      } catch (Exception var6) {
         return super.getVisualShape(state, level, pos, context);
      }
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      try {
         return this.lookupDelegate(state).getCollisionShape(level, pos, context);
      } catch (Exception var6) {
         return super.getCollisionShape(state, level, pos, context);
      }
   }

   protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      try {
         return this.lookupDelegate(state).getInteractionShape(level, pos);
      } catch (Exception var5) {
         return super.getInteractionShape(state, level, pos);
      }
   }

   protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      try {
         return this.lookupDelegate(state).getOcclusionShape(level, pos);
      } catch (Exception var5) {
         return super.getOcclusionShape(state, level, pos);
      }
   }

   private BlockState lookupDelegate(BlockState state) {
      try {
         return (BlockState)this.delegateLookup
            .get(
               (BlockState)state.setValue(WATERLOGGED, false),
               () -> (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.wall
                              .defaultBlockState()
                              .setValue(NORTH_WALL, (WallSide)state.getValue(NORTH_WALL)))
                           .setValue(EAST_WALL, (WallSide)state.getValue(EAST_WALL)))
                        .setValue(SOUTH_WALL, (WallSide)state.getValue(SOUTH_WALL)))
                     .setValue(WEST_WALL, (WallSide)state.getValue(WEST_WALL)))
                  .setValue(UP, (Boolean)state.getValue(UP))
            );
      } catch (ExecutionException e) {
         return this.wall.defaultBlockState();
      }
   }
}
