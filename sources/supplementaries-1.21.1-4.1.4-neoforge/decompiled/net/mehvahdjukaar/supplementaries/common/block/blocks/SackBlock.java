package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.entity.ImprovedFallingBlockEntity;
import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.IRopeConnection;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SackBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SackBlock extends ColoredFallingBlock implements EntityBlock, SimpleWaterloggedBlock {
   public static final VoxelShape SHAPE_CLOSED = Shapes.or(
      Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0), new VoxelShape[]{Block.box(6.0, 12.0, 6.0, 10.0, 13.0, 10.0), Block.box(5.0, 13.0, 5.0, 11.0, 16.0, 11.0)}
   );
   public static final VoxelShape SHAPE_OPEN = Shapes.or(
      Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0), new VoxelShape[]{Block.box(6.0, 12.0, 6.0, 10.0, 13.0, 10.0), Block.box(3.0, 13.0, 3.0, 13.0, 14.0, 13.0)}
   );
   public static final ResourceLocation CONTENTS = ResourceLocation.withDefaultNamespace("contents");
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final MapCodec<SackBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            ColorRGBA.CODEC.fieldOf("falling_dust_color").forGetter(coloredFallingBlock -> coloredFallingBlock.dustColor), propertiesCodec()
         )
         .apply(instance, SackBlock::new)
   );

   public SackBlock(ColorRGBA color, Properties properties) {
      super(color, properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OPEN, false)).setValue(WATERLOGGED, false));
   }

   public static boolean canFall(BlockPos pos, LevelAccessor world) {
      return (world.isEmptyBlock(pos.below()) || isFree(world.getBlockState(pos.below())))
         && pos.getY() >= world.getMinBuildHeight()
         && !IRopeConnection.isSupportingCeiling(pos.above(), world);
   }

   public MapCodec<ColoredFallingBlock> codec() {
      return CODEC;
   }

   public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (state.getBlock() != oldState.getBlock()) {
         worldIn.scheduleTick(pos, this, this.getDelayAfterPlace());
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN, WATERLOGGED});
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      return super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      if (level.getBlockEntity(pos) instanceof SackBlockTile tile) {
         tile.recheckOpen();
         if (canFall(pos, level)) {
            ImprovedFallingBlockEntity entity = ImprovedFallingBlockEntity.fall(ModEntities.FALLING_SACK.get(), level, pos, state, true);
            entity.blockData = tile.saveWithFullMetadata(level.registryAccess());
            float power = this.getAnalogOutputSignal(state, level, pos) / 15.0F;
            entity.setHurtsEntities(1.0F + power * 5.0F, 40);
         }
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new SackBlockTile(pPos, pState);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (player.isSpectator()) {
         return InteractionResult.CONSUME;
      } else if (level.getBlockEntity(pos) instanceof SackBlockTile tile && player instanceof ServerPlayer sp) {
         TileOrEntityTarget target = TileOrEntityTarget.of(tile);
         PlatHelper.openCustomMenu(sp, tile, p -> {
            target.write(p);
            p.writeInt(tile.getContainerSize());
         });
         PiglinAi.angerNearbyPiglins(player, true);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }

   public BlockState playerWillDestroy(Level worldIn, BlockPos pos, BlockState state, Player player) {
      if (worldIn.getBlockEntity(pos) instanceof SackBlockTile tile) {
         Utils.spawnItemWithTileData(player, tile);
      }

      return super.playerWillDestroy(worldIn, pos, state, player);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof SackBlockTile tile) {
         builder = builder.withDynamicDrop(CONTENTS, context -> {
            for (int i = 0; i < tile.getContainerSize(); i++) {
               context.accept(tile.getItem(i));
            }
         });
      }

      return super.getDrops(state, builder);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      if (level.getBlockEntity(pos) instanceof SackBlockTile tile) {
         Utils.saveTileToItem(tile);
      }

      return super.getCloneItemStack(level, pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return state.getValue(OPEN) ? SHAPE_OPEN : SHAPE_CLOSED;
   }

   public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         worldIn.updateNeighbourForOutputSignal(pos, state.getBlock());
         super.onRemove(state, worldIn, pos, newState, isMoving);
      }
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof Container tile ? AbstractContainerMenu.getRedstoneSignalFromContainer(tile) : 0;
   }

   public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof MenuProvider menuProvider ? menuProvider : null;
   }

   public void onLand(Level level, BlockPos pos, BlockState state, BlockState state1, FallingBlockEntity blockEntity) {
      super.onLand(level, pos, state, state1, blockEntity);
      if (!blockEntity.isSilent()) {
         level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
      }

      level.scheduleTick(pos, this, this.getDelayAfterPlace());
   }
}
