package sereneseasons.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import sereneseasons.api.SSBlockEntities;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.block.entity.SeasonSensorBlockEntity;
import sereneseasons.init.ModConfig;
import sereneseasons.season.SeasonTime;

public class SeasonSensorBlock extends BaseEntityBlock {
   public static final MapCodec<SeasonSensorBlock> CODEC = simpleCodec(SeasonSensorBlock::new);
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);
   public static final IntegerProperty SEASON = IntegerProperty.create("season", 0, 3);

   public SeasonSensorBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWER, 0)).setValue(SEASON, 0));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext selectionContext) {
      return SHAPE;
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter reader, BlockPos pos, Direction direction) {
      return (Integer)state.getValue(POWER);
   }

   public void updatePower(Level world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      if (ModConfig.seasons.isDimensionWhitelisted(world.dimension())) {
         BlockState currentState = world.getBlockState(pos);
         int power = 0;
         int startTicks = (Integer)currentState.getValue(SEASON) * SeasonTime.ZERO.getSeasonDuration();
         int endTicks = ((Integer)currentState.getValue(SEASON) + 1) * SeasonTime.ZERO.getSeasonDuration();
         int currentTicks = SeasonHelper.getSeasonState(world).getSeasonCycleTicks();
         if (currentTicks >= startTicks && currentTicks <= endTicks) {
            float delta = (float)(currentTicks - startTicks) / SeasonTime.ZERO.getSeasonDuration();
            power = (int)Math.min(delta * 15.0F + 1.0F, 15.0F);
         }

         if ((Integer)currentState.getValue(POWER) != power) {
            world.setBlock(pos, (BlockState)currentState.setValue(POWER, power), 3);
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult rayTraceResult) {
      if (player.mayBuild()) {
         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         BlockState blockstate = (BlockState)state.cycle(SEASON);
         level.setBlock(pos, blockstate, 4);
         this.updatePower(level, pos);
         return InteractionResult.SUCCESS;
      } else {
         return super.useWithoutItem(state, level, pos, player, rayTraceResult);
      }
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SeasonSensorBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide && level.dimensionType().hasSkyLight()
         ? createTickerHelper(type, SSBlockEntities.SEASON_SENSOR, SeasonSensorBlock::tickEntity)
         : null;
   }

   private static void tickEntity(Level level, BlockPos pos, BlockState state, SeasonSensorBlockEntity entity) {
      if (level != null && !level.isClientSide && SeasonHelper.getSeasonState(level).getSeasonCycleTicks() % 20L == 0L) {
         Block block = state.getBlock();
         if (block instanceof SeasonSensorBlock) {
            ((SeasonSensorBlock)block).updatePower(level, pos);
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWER, SEASON});
   }
}
