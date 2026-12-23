package com.ordana.immersive_weathering.blocks;

import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.entities.FallingLayerEntity;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModTags;
import com.ordana.immersive_weathering.util.EnchantmentCompat;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import java.util.Arrays;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LeafPileBlock extends LayerBlock implements BonemealableBlock {
   private static final int FIRE_SPREAD = 30;
   private static final int FLAMMABILITY = 60;
   public static final IntegerProperty LAYERS = ModBlockProperties.LEAF_LAYERS;
   public static final IntegerProperty AGE = ModBlockProperties.AGE;
   private static final VoxelShape[] SHAPE_BY_LAYER_L = new VoxelShape[9];
   private static final float[] COLLISIONS = new float[]{1.0F, 0.999F, 0.998F, 0.997F, 0.996F, 0.994F, 0.993F, 0.992F};
   private final boolean canBeBonemealed;
   private final boolean hasThorns;
   private final LeavesType leafType;

   public LeafPileBlock(Properties settings, LeavesType leafType) {
      super(settings);
      this.leafType = leafType;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LAYERS, 1)).setValue(AGE, 0));
      String name = leafType.id.getPath();
      this.canBeBonemealed = name.contains("flower");
      this.hasThorns = name.equals("spruce");
      RegHelper.registerBlockFlammability(this, 30, 60);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AGE});
   }

   public LeavesType getLeafType() {
      return this.leafType;
   }

   @Override
   public int getLayers(BlockState state) {
      return (Integer)state.getValue(LAYERS);
   }

   @Override
   public IntegerProperty layerProperty() {
      return LAYERS;
   }

   public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      return 1;
   }

   @Override
   public VoxelShape getDefaultShape(BlockState state) {
      return SHAPE_BY_LAYER_L[state.getValue(LAYERS)];
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      int layers = this.getLayers(state);
      if (layers > 3
         && CommonConfigs.LEAF_PILES_SLOW.get()
         && entity instanceof LivingEntity
         && !(entity instanceof Fox)
         && !(entity instanceof Bee)
         && EnchantmentCompat.getEnchantmentLevel((LivingEntity)entity, Enchantments.DEPTH_STRIDER) <= 0) {
         float stuck = COLLISIONS[Math.max(0, layers - 1)];
         entity.makeStuckInBlock(state, new Vec3(stuck, 1.0, stuck));
         if (layers >= 6
            && this.hasThorns
            && !level.isClientSide
            && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())
            && !(entity instanceof Player player && !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty())) {
            double d = Math.abs(entity.getX() - entity.xOld);
            double e = Math.abs(entity.getZ() - entity.zOld);
            if (d >= 0.003F || e >= 0.003F) {
               entity.hurt(level.damageSources().sweetBerryBush(), 0.5F * (layers - 5));
            }
         }
      }
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (context instanceof EntityCollisionContext c) {
         Entity e = c.getEntity();
         if (e instanceof FallingLayerEntity) {
            return SHAPE_BY_LAYER_L[state.getValue(LAYERS)];
         }
      }

      return Shapes.empty();
   }

   @Override
   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE_BY_LAYER_L[this.getLayers(state)];
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockState bottomState = level.getBlockState(pos.below());
      if (bottomState.getBlock() instanceof LeavesBlock) {
         return true;
      } else {
         return state.getValue(LAYERS) != 0 && !bottomState.isFaceSturdy(level, pos.below(), Direction.UP)
            ? false
            : !this.shouldFall(state, level.getBlockState(pos.below()));
      }
   }

   @Override
   public boolean shouldFall(BlockState state, BlockState belowState) {
      return (state.getValue(LAYERS) != 0 || !belowState.is(Blocks.WATER)) && !belowState.is(ModTags.LEAF_PILES) ? super.shouldFall(state, belowState) : false;
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if (direction == Direction.DOWN && (Integer)state.getValue(LAYERS) <= 1) {
         state = (BlockState)state.setValue(LAYERS, neighborState.is(Blocks.WATER) ? 0 : 1);
      }

      return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
   }

   @Override
   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      int i = (Integer)state.getValue(LAYERS);
      return context.getItemInHand().is(this.asItem()) && i < 8 && i > 0 ? true : i < 3;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockState blockState = ctx.getLevel().getBlockState(ctx.getClickedPos());
      if (blockState.is(this)) {
         int i = (Integer)blockState.getValue(LAYERS);
         return (BlockState)blockState.setValue(LAYERS, Math.min(8, i + 1));
      } else if (blockState.getFluidState().is(Fluids.WATER)) {
         return null;
      } else {
         BlockState below = ctx.getLevel().getBlockState(ctx.getClickedPos().below());
         if (below.getFluidState().is(Fluids.WATER)) {
            return !blockState.isAir() ? null : (BlockState)this.defaultBlockState().setValue(LAYERS, 0);
         } else {
            return super.getStateForPlacement(ctx);
         }
      }
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return this.canBeBonemealed;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return this.canBeBonemealed;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      for (Direction direction : Direction.values()) {
         if (random.nextFloat() > 0.5F) {
            BlockPos targetPos = pos.relative(direction);
            BlockState targetBlock = level.getBlockState(targetPos);
            WeatheringHelper.getAzaleaGrowth(targetBlock).ifPresent(s -> level.setBlockAndUpdate(targetPos, s));
         }
      }
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource r) {
      int age = (Integer)state.getValue(AGE);
      int layers = (Integer)state.getValue(LAYERS);
      if (age == 10) {
         level.destroyBlock(pos, true);
      } else if (age > 0 && level.random.nextBoolean()) {
         if (level.random.nextFloat() > 0.8 && level.getBlockState(pos.below()).is(ModTags.DIRT_BASE_BLOCKS)) {
            if (state.is(ModTags.LEAFY_LEAVES)) {
               level.setBlockAndUpdate(pos.below(), ModBlocks.LOAM.get().defaultBlockState());
            } else if (state.is(ModTags.PINE_LEAVES)) {
               level.setBlockAndUpdate(pos.below(), Blocks.PODZOL.defaultBlockState());
            }
         }

         level.setBlockAndUpdate(pos, (BlockState)((BlockState)state.setValue(AGE, age + 1)).setValue(LAYERS, layers <= 1 ? layers : layers - 1));
      }
   }

   static {
      Arrays.setAll(SHAPE_BY_LAYER_L, l -> Block.box(0.0, 0.0, 0.0, 16.0, l * 2, 16.0));
      SHAPE_BY_LAYER_L[0] = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
   }
}
