package snownee.snow.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import snownee.kiwi.util.NotNullByDefault;
import snownee.snow.CoreModule;
import snownee.snow.Hooks;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.SnowVariant;

@NotNullByDefault
@Mixin(value = SnowLayerBlock.class, priority = 500)
public class SnowLayerBlockMixin extends Block implements SnowVariant {
   @Unique
   private static final VoxelShape[] SNOW_SHAPES_MAGIC = new VoxelShape[]{
      Shapes.empty(),
      Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0)
   };
   @Final
   @Shadow
   protected static VoxelShape[] SHAPE_BY_LAYER;

   public SnowLayerBlockMixin(Properties properties) {
      super(properties);
   }

   @WrapMethod(method = "getCollisionShape")
   private VoxelShape srm_getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, Operation<VoxelShape> original) {
      int layers = (Integer)state.getValue(SnowLayerBlock.LAYERS);
      if (!SnowCommonConfig.thinnerBoundingBox) {
         return SHAPE_BY_LAYER[layers - 1];
      }

      if (layers == 8) {
         return Shapes.block();
      }

      if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() != null) {
         Entity entity = entityContext.getEntity();
         if (entity.getType() == EntityType.FALLING_BLOCK) {
            return SHAPE_BY_LAYER[layers - 1];
         }
      }

      return SNOW_SHAPES_MAGIC[layers - 1];
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (Hooks.isFallable(state)) {
         level.scheduleTick(pos, this, this.srm$getDelayAfterPlace());
      }
   }

   @WrapMethod(method = "updateShape")
   private BlockState srm_updateShape(
      BlockState stateIn,
      Direction facing,
      BlockState facingState,
      LevelAccessor level,
      BlockPos currentPos,
      BlockPos facingPos,
      Operation<BlockState> original
   ) {
      if (Hooks.isFallable(stateIn)) {
         level.scheduleTick(currentPos, this, this.srm$getDelayAfterPlace());
         return stateIn;
      } else {
         return (BlockState)original.call(new Object[]{stateIn, facing, facingState, level, currentPos, facingPos});
      }
   }

   @WrapOperation(
      method = "canSurvive",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
   )
   private boolean srm_canSurvive(BlockState blockState, Block block, Operation<Boolean> original) {
      return blockState.getBlock() instanceof SnowLayerBlock || (Boolean)original.call(new Object[]{blockState, block});
   }

   @Unique
   protected int srm$getDelayAfterPlace() {
      return 2;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      BlockPos posDown = pos.below();
      if (Hooks.canFallThrough(level.getBlockState(posDown), level, posDown)) {
         level.setBlockAndUpdate(pos, this.srm$getRaw(state, level, pos));
         FallingBlockEntity.fall(
            level, pos, (BlockState)Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, (Integer)state.getValue(SnowLayerBlock.LAYERS))
         );
      }
   }

   @WrapMethod(method = "randomTick")
   private void srm_randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
      Hooks.randomTick(state, level, pos, random);
   }

   @WrapMethod(method = "canBeReplaced")
   private boolean srm_canBeReplaced(BlockState blockState, BlockPlaceContext useContext, Operation<Boolean> original) {
      return Hooks.canBeReplaced(blockState, useContext);
   }

   @Override
   public BlockState srm$decreaseLayer(BlockState state, Level level, BlockPos pos, boolean byPlayer) {
      int layers = (Integer)state.getValue(SnowLayerBlock.LAYERS) - 1;
      return layers > 0 ? (BlockState)state.setValue(SnowLayerBlock.LAYERS, layers) : this.srm$getRaw(state, level, pos);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult
   ) {
      return Hooks.useSnowWithItem(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult, this)
         ? ItemInteractionResult.sidedSuccess(level.isClientSide)
         : super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entityIn, float fallDistance) {
      if (SnowCommonConfig.snowReduceFallDamage) {
         BlockState stateBelow = level.getBlockState(pos.below());
         if (stateBelow.is(CoreModule.SNOW_TAG)) {
            entityIn.causeFallDamage(fallDistance, 0.2F, level.damageSources().fall());
         } else {
            state = level.getBlockState(pos);
            entityIn.causeFallDamage(fallDistance, 1.0F - ((Integer)state.getValue(SnowLayerBlock.LAYERS)).intValue() * 0.1F, level.damageSources().fall());
         }
      } else {
         super.fallOn(level, state, pos, entityIn, fallDistance);
      }
   }

   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entityIn) {
      if (SnowCommonConfig.thinnerBoundingBox && state.is(this)) {
         int layers = (Integer)state.getValue(SnowLayerBlock.LAYERS) - 2;
         if (layers > 0) {
            double d0 = Math.abs(entityIn.getDeltaMovement().y);
            if (d0 < 0.1 && !entityIn.isSteppingCarefully()) {
               double d1 = 1.0F - layers * 0.05F;
               entityIn.setDeltaMovement(entityIn.getDeltaMovement().multiply(d1, 1.0, d1));
            }
         }
      }
   }

   @Override
   public int srm$layers(BlockState state, BlockGetter level, BlockPos pos) {
      return (Integer)state.getValue(SnowLayerBlock.LAYERS);
   }

   @Override
   public int srm$maxLayers(BlockState state, Level level, BlockPos pos2) {
      return 8;
   }
}
