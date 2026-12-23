package net.conczin.immersive_furniture.block;

import net.conczin.immersive_furniture.block.entity.FurnitureOffsetHolder;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FurnitureProxyBlock extends Block {
   public static final IntegerProperty OFFSET_X = IntegerProperty.create("offset_x", 0, 3);
   public static final IntegerProperty OFFSET_Y = IntegerProperty.create("offset_y", 0, 3);
   public static final IntegerProperty OFFSET_Z = IntegerProperty.create("offset_z", 0, 3);
   public static final DirectionProperty FACING = BaseFurnitureBlock.FACING;
   public static final BooleanProperty WATERLOGGED = BaseFurnitureBlock.WATERLOGGED;

   public FurnitureProxyBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OFFSET_X, 0)).setValue(OFFSET_Y, 0))
                  .setValue(OFFSET_Z, 0))
               .setValue(FACING, Direction.NORTH))
            .setValue(WATERLOGGED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{OFFSET_X, OFFSET_Y, OFFSET_Z, FACING, WATERLOGGED});
   }

   public BlockPos getBasePos(BlockState state, BlockPos pos) {
      Direction direction = (Direction)state.getValue(FACING);
      int offsetX = (Integer)state.getValue(OFFSET_X);
      int offsetY = (Integer)state.getValue(OFFSET_Y);
      int offsetZ = (Integer)state.getValue(OFFSET_Z);
      return BaseFurnitureBlock.getProxyPosition(pos, direction, -offsetX, -offsetY, -offsetZ);
   }

   @Nullable
   protected BlockState getLoadedBlockState(LevelReader level, BlockPos pos) {
      int chunkX = SectionPos.blockToSectionCoord(pos.getX());
      int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
      ChunkAccess chunk = (ChunkAccess)(level instanceof ServerLevel serverLevel
         ? serverLevel.getChunkSource().getChunkNow(chunkX, chunkZ)
         : level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false));
      return chunk == null ? null : chunk.getBlockState(pos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
      VoxelShape shape = this.resolveShape(state, blockGetter, pos);
      return shape != null && !shape.isEmpty() ? shape : Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
      VoxelShape shape = this.resolveShape(state, blockGetter, pos);
      return shape != null ? shape : super.getCollisionShape(state, blockGetter, pos, context);
   }

   protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      return 0;
   }

   protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return stack.is(Items.MALLET) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : super.useItemOn(stack, state, level, pos, player, hand, hit);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      BlockPos basePos = this.getBasePos(state, pos);
      BlockState baseState = this.getLoadedBlockState(level, basePos);
      if (baseState != null) {
         BlockHitResult adjustedHit = new BlockHitResult(hit.getLocation(), hit.getDirection(), basePos, hit.isInside());
         if (this.canRedispatch(player, pos, basePos, baseState)) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            serverPlayer.gameMode.useItemOn(serverPlayer, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, adjustedHit);
         } else {
            baseState.useWithoutItem(level, player, adjustedHit);
         }
      }

      return InteractionResult.PASS;
   }

   private boolean canRedispatch(Player player, BlockPos pos, BlockPos basePos, BlockState baseState) {
      return player instanceof ServerPlayer && !basePos.equals(pos) && !(baseState.getBlock() instanceof FurnitureProxyBlock);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide) {
         BlockPos basePos = this.getBasePos(state, pos);
         BlockState baseState = this.getLoadedBlockState(level, basePos);
         if (baseState != null && baseState.getBlock() instanceof BaseFurnitureBlock furnitureBlock) {
            furnitureBlock.playerWillDestroy(level, basePos, baseState, player);
            level.destroyBlock(basePos, !player.isCreative());
         }
      }

      super.playerWillDestroy(level, pos, state, player);
      return state;
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      BlockPos basePos = this.getBasePos(state, currentPos);
      BlockState baseState = this.getLoadedBlockState(level, basePos);
      return baseState != null && !(baseState.getBlock() instanceof BaseFurnitureBlock)
         ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
         : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      BlockPos basePos = this.getBasePos(state, pos);
      BlockState baseState = this.getLoadedBlockState(level, basePos);
      return baseState != null && baseState.getBlock() instanceof BaseFurnitureBlock baseBlock
         ? baseBlock.getCloneItemStack(level, basePos, baseState)
         : ItemStack.EMPTY;
   }

   private VoxelShape resolveShape(BlockState state, BlockGetter blockGetter, BlockPos pos) {
      if (!(blockGetter instanceof LevelReader level)) {
         return null;
      } else {
         BlockPos basePos = this.getBasePos(state, pos);
         BlockState baseState = this.getLoadedBlockState(level, basePos);
         if (baseState != null && baseState.getBlock() instanceof BaseFurnitureBlock baseBlock) {
            FurnitureData data = baseBlock.getData(baseState, level, basePos);
            if (data == null) {
               return null;
            }

            VoxelShape shape = data.getShapeLazy(
               (Direction)state.getValue(FACING),
               baseState.getValue(BaseFurnitureBlock.ACTIVE) ? 1 : 0,
               (Integer)state.getValue(OFFSET_X),
               (Integer)state.getValue(OFFSET_Y),
               (Integer)state.getValue(OFFSET_Z)
            );
            if (shape == null) {
               return null;
            }

            if (level.getBlockEntity(basePos) instanceof FurnitureOffsetHolder holder) {
               double offsetX = holder.getSubOffsetX() / 16.0 - 0.5;
               double offsetY = holder.getSubOffsetY() / 16.0 - 0.5;
               double offsetZ = holder.getSubOffsetZ() / 16.0 - 0.5;
               if (offsetX != 0.0 || offsetY != 0.0 || offsetZ != 0.0) {
                  shape = shape.move(offsetX, offsetY, offsetZ);
               }
            }

            return shape;
         } else {
            return null;
         }
      }
   }
}
