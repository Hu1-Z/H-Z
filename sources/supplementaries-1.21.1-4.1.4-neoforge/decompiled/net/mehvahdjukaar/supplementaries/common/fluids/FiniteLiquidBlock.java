package net.mehvahdjukaar.supplementaries.common.fluids;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FiniteLiquidBlock extends Block implements BucketPickup, LiquidBlockContainer {
   public static final VoxelShape STABLE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   public static final IntegerProperty MISSING_LEVELS = BlockStateProperties.LEVEL;
   public final int maxLevel;
   private final List<FluidState> stateCache;
   private final FiniteFluid fluid;
   private boolean fluidStateCacheInitialized = false;

   public FiniteLiquidBlock(Supplier<? extends FiniteFluid> supplier, Properties arg) {
      super(arg);
      this.fluid = supplier.get();
      this.maxLevel = this.fluid.maxLayers;
      assert this.maxLevel <= 16;
      this.stateCache = Lists.newArrayList();
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(MISSING_LEVELS, 0));
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      super.animateTick(state, level, pos, random);
   }

   public FluidState getFluidState(BlockState state) {
      int i = (Integer)state.getValue(MISSING_LEVELS);
      if (!this.fluidStateCacheInitialized) {
         this.initFluidStateCache();
      }

      return this.stateCache.get(Math.min(i, this.maxLevel));
   }

   protected synchronized void initFluidStateCache() {
      if (!this.fluidStateCacheInitialized) {
         this.stateCache.add(this.fluid.makeState(this.maxLevel));

         for (int i = 1; i < this.maxLevel; i++) {
            this.stateCache.add(this.fluid.makeState(this.maxLevel - i));
         }

         this.fluidStateCacheInitialized = true;
      }
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return context.isAbove(STABLE_SHAPE, pos, true)
            && state.getValue(MISSING_LEVELS) == 0
            && context.canStandOnFluid(level.getFluidState(pos.above()), state.getFluidState())
         ? STABLE_SHAPE
         : Shapes.empty();
   }

   public boolean isRandomlyTicking(BlockState state) {
      return state.getFluidState().isRandomlyTicking();
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      state.getFluidState().randomTick(level, pos, random);
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return false;
   }

   public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction direction) {
      return adjacentBlockState.getFluidState().getType().isSame(this.fluid);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public List<ItemStack> getDrops(BlockState arg, net.minecraft.world.level.storage.loot.LootParams.Builder arg2) {
      return Collections.emptyList();
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      level.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      if (state.getFluidState().isSource() || neighborState.getFluidState().isSource()) {
         level.scheduleTick(currentPos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      level.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{MISSING_LEVELS});
   }

   public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
      AtomicInteger currentLevel = new AtomicInteger(state.getFluidState().getAmount());
      Map<BlockPos, Integer> posList = new HashMap<>();
      posList.put(pos, 0);
      this.findConnectedFluids(level, pos, posList, currentLevel);
      if (currentLevel.get() < this.maxLevel) {
         return ItemStack.EMPTY;
      }

      for (Entry<BlockPos, Integer> entry : posList.entrySet()) {
         BlockPos p = entry.getKey();
         Integer value = entry.getValue();
         if (value == 0) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 11);
         } else {
            level.setBlock(p, this.fluid.makeState(value).createLegacyBlock(), 11);
         }
      }

      return new ItemStack(this.fluid.getBucket());
   }

   private void findConnectedFluids(LevelAccessor level, BlockPos pos, Map<BlockPos, Integer> remainders, AtomicInteger currentLevel) {
      Queue<BlockPos> queue = new LinkedList<>();
      queue.offer(pos);

      while (!queue.isEmpty()) {
         BlockPos currentPos = queue.poll();

         for (Direction direction : Plane.HORIZONTAL) {
            if (currentLevel.get() >= this.maxLevel) {
               return;
            }

            BlockPos newPos = currentPos.relative(direction);
            if (!remainders.containsKey(newPos)) {
               BlockState state = level.getBlockState(newPos);
               if (state.getBlock() instanceof FiniteLiquidBlock) {
                  int l = state.getFluidState().getAmount();
                  if (l > 0) {
                     currentLevel.addAndGet(l);
                     remainders.put(newPos, Math.max(0, currentLevel.get() - this.maxLevel));
                     queue.offer(newPos);
                  }
               }
            }
         }
      }
   }

   public Optional<SoundEvent> getPickupSound() {
      return this.fluid.getPickupSound();
   }

   public boolean canPlaceLiquid(Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return fluid == this.fluid;
   }

   public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
      int currentLevel = (Integer)state.getValue(MISSING_LEVELS);
      level.setBlock(pos, (BlockState)state.setValue(MISSING_LEVELS, (Integer)fluidState.createLegacyBlock().getValue(MISSING_LEVELS)), 3);
      return false;
   }
}
