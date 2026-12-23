package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import net.mehvahdjukaar.moonlight.api.events.IFireConsumeBlockEvent;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.ISimpleBrushable;
import net.mehvahdjukaar.supplementaries.common.entities.FallingAshEntity;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AshLayerBlock extends ColoredFallingBlock implements ISimpleBrushable {
   public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
   public static final MapCodec<AshLayerBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            ColorRGBA.CODEC.fieldOf("falling_dust_color").forGetter(coloredFallingBlock -> coloredFallingBlock.dustColor), propertiesCodec()
         )
         .apply(instance, AshLayerBlock::new)
   );
   public static final ThreadLocal<Boolean> RECURSION_HACK = ThreadLocal.withInitial(() -> false);
   public static final int GRASS_SPREAD_WIDTH = 3;
   private static final int MAX_LAYERS = 8;
   protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[9];

   public AshLayerBlock(ColorRGBA color, Properties properties) {
      super(color, properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(LAYERS, 1));
   }

   public static void tryConvertToAsh(IFireConsumeBlockEvent event) {
      double chance = CommonConfigs.Building.ASH_BURN_CHANCE.get();
      BlockState state = event.getState();
      if (chance != 0.0 && state.isSolid()) {
         LevelAccessor level = event.getLevel();
         BlockPos pos = event.getPos();
         if (event.getFinalState() != null) {
            return;
         }

         Item i = state.getBlock().asItem();
         int count = PlatHelper.getBurnTime(i.getDefaultInstance()) / 100;
         if (i.builtInRegistryHolder().is(ItemTags.LOGS_THAT_BURN)) {
            count += 2;
         }

         if (count > 0) {
            int layers = Mth.clamp(level.getRandom().nextInt(count), 1, 8);
            if (layers != 0) {
               if (level instanceof ServerLevel sl) {
                  sl.sendParticles(ModParticles.ASH_PARTICLE.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10 + layers, 0.5, 0.5, 0.5, 0.0);
               }

               event.setFinalState((BlockState)ModRegistry.ASH_BLOCK.get().defaultBlockState().setValue(LAYERS, layers));
            }
         }
      }
   }

   public static boolean applyBonemeal(ItemStack stack, Level level, BlockPos pos, Player player) {
      BlockState blockstate = level.getBlockState(pos);
      if (blockstate.getBlock() instanceof BonemealableBlock bonemealableblock && bonemealableblock.isValidBonemealTarget(level, pos, blockstate)) {
         if (level instanceof ServerLevel serverLevel) {
            if (bonemealableblock.isBonemealSuccess(level, level.random, pos, blockstate)) {
               bonemealableblock.performBonemeal(serverLevel, level.random, pos, blockstate);
            }

            stack.shrink(1);
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean updateBasaltBelow(BlockPos selfPos, Level level) {
      if (level.getBlockState(selfPos.below()) == Blocks.BASALT.defaultBlockState()) {
         level.setBlock(selfPos.below(), ModRegistry.ASHEN_BASALT.get().defaultBlockState(), 2);
         return true;
      } else {
         return false;
      }
   }

   public MapCodec<ColoredFallingBlock> codec() {
      return CODEC;
   }

   @Override
   public boolean brush(
      BlockState state, BlockPos pos, Level level, ItemStack stack, Player livingEntity, HumanoidArm arm, BlockHitResult hit, Vec3 particlesDir
   ) {
      int layers = (Integer)state.getValue(LAYERS);
      if (layers > 1) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(LAYERS, layers - 1));
      } else {
         level.removeBlock(pos, false);
      }

      this.spawnBrushParticles(level, hit, (ParticleOptions)ModParticles.ASH_PARTICLE.get(), particlesDir, arm);
      level.playSound(livingEntity, pos, SoundEvents.BRUSH_SAND, SoundSource.BLOCKS);
      return true;
   }

   private void spawnBrushParticles(Level level, BlockHitResult hitResult, ParticleOptions particles, Vec3 del, HumanoidArm arm) {
      int i = arm == HumanoidArm.RIGHT ? 1 : -1;
      int j = level.getRandom().nextInt(12, 16);
      Direction direction = hitResult.getDirection();
      Vec3 pos = hitResult.getLocation();
      del = del.scale(0.1F);

      for (int k = 0; k < j; k++) {
         level.addParticle(
            particles,
            pos.x - (direction == Direction.WEST ? 1.0E-6F : 0.0F),
            pos.y,
            pos.z - (direction == Direction.NORTH ? 1.0E-6F : 0.0F),
            del.x() * i * 3.0 * level.getRandom().nextDouble(),
            0.0,
            del.z() * i * 3.0 * level.getRandom().nextDouble()
         );
      }
   }

   public void onProjectileHit(Level level, BlockState state, BlockHitResult pHit, Projectile projectile) {
      BlockPos pos = pHit.getBlockPos();
      if (projectile instanceof ThrownPotion potion
         && ((PotionContents)potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)).is(Potions.WATER)) {
         Entity entity = projectile.getOwner();
         boolean flag = entity == null || entity instanceof Player || PlatHelper.isMobGriefingOn(level, entity);
         if (flag) {
            this.removeOneLayer(state, pos, level);
         }
      }
   }

   public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (state.getBlock() != oldState.getBlock()) {
         worldIn.scheduleTick(pos, this, this.getDelayAfterPlace());
      }
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      if (pContext instanceof EntityCollisionContext c) {
         Entity e = c.getEntity();
         if (e instanceof LivingEntity) {
            return SHAPE_BY_LAYER[pState.getValue(LAYERS) - 1];
         }
      }

      return this.getShape(pState, pLevel, pPos, pContext);
   }

   public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
      return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
   }

   public VoxelShape getVisualShape(BlockState pState, BlockGetter pReader, BlockPos pPos, CollisionContext pContext) {
      return SHAPE_BY_LAYER[pState.getValue(LAYERS)];
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
      return pathType == PathComputationType.LAND ? (Integer)state.getValue(LAYERS) <= 4 : false;
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos otherPos) {
      if (world instanceof ServerLevel serverLevel) {
         BlockPos pos = currentPos.above();

         for (BlockState state1 = world.getBlockState(pos); state1.is(this); state1 = serverLevel.getBlockState(pos)) {
            serverLevel.scheduleTick(pos, this, this.getDelayAfterPlace());
            pos = pos.above();
         }

         updateBasaltBelow(currentPos, serverLevel);
      }

      return super.updateShape(state, direction, facingState, world, currentPos, otherPos);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource pRand) {
      BlockState below = level.getBlockState(pos.below());
      if ((FallingAshEntity.isFree(below) || this.hasIncompleteAshPileBelow(below)) && pos.getY() >= level.getMinBuildHeight()) {
         while (state.is(this)) {
            FallingBlockEntity fallingblockentity = FallingAshEntity.fall(level, pos, state);
            this.falling(fallingblockentity);
            pos = pos.above();
            state = level.getBlockState(pos);
         }
      }
   }

   private boolean hasIncompleteAshPileBelow(BlockState state) {
      return state.is(this) && (Integer)state.getValue(LAYERS) != 8;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         int i = (Integer)blockstate.getValue(LAYERS);
         return (BlockState)blockstate.setValue(LAYERS, Math.min(8, i + 1));
      } else {
         return super.getStateForPlacement(context);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LAYERS});
   }

   public void randomTick(BlockState pState, ServerLevel level, BlockPos pPos, RandomSource pRandom) {
      if (CommonConfigs.Building.ASH_RAIN.get() && level.isRainingAt(pPos.above()) && level.random.nextInt(4) == 0) {
         this.removeOneLayer(pState, pPos, level);
      }
   }

   public void handlePrecipitation(BlockState pState, Level level, BlockPos pPos, Precipitation pPrecipitation) {
      super.handlePrecipitation(pState, level, pPos, pPrecipitation);
      if (CommonConfigs.Building.ASH_RAIN.get() && level.random.nextInt(2) == 0) {
         this.removeOneLayer(pState, pPos, level);
      }
   }

   private void removeOneLayer(BlockState state, BlockPos pos, Level level) {
      int levels = (Integer)state.getValue(LAYERS);
      if (levels > 1) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(LAYERS, levels - 1));
      } else {
         level.removeBlock(pos, false);
      }
   }

   public boolean canBeReplaced(BlockState pState, BlockPlaceContext useContext) {
      int i = (Integer)pState.getValue(LAYERS);
      if (useContext.getItemInHand().is(this.asItem()) && i < 8) {
         boolean ret = true;
         if (RECURSION_HACK.get()) {
            return true;
         }

         RECURSION_HACK.set(true);
         if (useContext.replacingClickedOnBlock()) {
            ret = useContext.getClickedFace() == Direction.UP;
         }

         RECURSION_HACK.set(false);
         return ret;
      } else {
         return i <= 3;
      }
   }

   public boolean canBeReplaced(BlockState state, Fluid fluid) {
      return true;
   }

   private void addParticle(Entity entity, BlockPos pos, Level level, int layers, float upSpeed) {
      level.addParticle(
         (ParticleOptions)ModParticles.ASH_PARTICLE.get(),
         entity.getX(),
         pos.getY() + layers * 0.125F,
         entity.getZ(),
         Mth.randomBetween(level.random, -1.0F, 1.0F) * 0.083333336F,
         upSpeed,
         Mth.randomBetween(level.random, -1.0F, 1.0F) * 0.083333336F
      );
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (level.isClientSide && (!(entity instanceof LivingEntity) || entity.getBlockStateOn().is(this))) {
         boolean bl = entity.xOld != entity.getX() || entity.zOld != entity.getZ();
         if (bl && level.random.nextInt(2) == 0) {
            this.addParticle(entity, pos, level, (Integer)state.getValue(LAYERS), 0.05F);
         }
      }

      super.entityInside(state, level, pos, entity);
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float height) {
      int layers = (Integer)state.getValue(LAYERS);
      entity.causeFallDamage(height, layers > 2 ? 0.3F : 1.0F, level.damageSources().fall());
      if (level.isClientSide) {
         for (int i = 0; i < Math.min(12.0, height * 1.4); i++) {
            this.addParticle(entity, pos, level, layers, 0.12F);
         }
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      updateBasaltBelow(pos, level);
   }

   public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaceableState, FallingBlockEntity fallingBlock) {
      super.onLand(level, pos, state, replaceableState, fallingBlock);
      updateBasaltBelow(pos, level);
   }

   static {
      Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(0.0, 0.0, 0.0, 16.0, Math.max(0.5, l * 2.0), 16.0));
   }
}
