package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidConsumer;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PancakeBlock extends WaterBlock implements ISoftFluidConsumer {
   public static final IntegerProperty PANCAKES = ModBlockProperties.PANCAKES_1_8;
   public static final EnumProperty<ModBlockProperties.Topping> TOPPING = ModBlockProperties.TOPPING;
   protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[8];

   public PancakeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(PANCAKES, 1))
               .setValue(TOPPING, ModBlockProperties.Topping.NONE))
            .setValue(WATERLOGGED, false)
      );
   }

   public static boolean setTopping(BlockState state, Level worldIn, BlockPos pos, ModBlockProperties.Topping topping) {
      if (state.getValue(TOPPING) == ModBlockProperties.Topping.NONE && topping != ModBlockProperties.Topping.NONE) {
         if (!worldIn.isClientSide) {
            worldIn.setBlock(pos, (BlockState)state.setValue(TOPPING, topping), 3);
            worldIn.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
         }

         return true;
      } else {
         return false;
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (player.canEat(false)) {
         player.getFoodData().eat(1, 0.1F);
         player.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
         if (!level.isClientSide) {
            this.removeLayer(state, pos, level, player);
            return InteractionResult.CONSUME;
         } else {
            spawnEatingCrumbs(level, hitResult, state);
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private static void spawnEatingCrumbs(Level level, BlockHitResult hit, BlockState state) {
      RandomSource random = level.getRandom();
      Vec3 bite = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.05));
      BlockParticleOption crumb = new BlockParticleOption(ParticleTypes.BLOCK, state);

      for (int i = 0; i < 6; i++) {
         level.addParticle(
            crumb,
            bite.x + (random.nextFloat() - 0.5) * 0.2,
            bite.y + (random.nextFloat() - 0.5) * 0.2,
            bite.z + (random.nextFloat() - 0.5) * 0.2,
            0.0,
            0.05,
            0.0
         );
      }
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit
   ) {
      Item item = stack.getItem();
      Pair<ModBlockProperties.Topping, Item> found = ModBlockProperties.Topping.fromItem(stack, level.registryAccess());
      if (setTopping(state, level, pos, (ModBlockProperties.Topping)found.getFirst())) {
         Item empty = (Item)found.getSecond();
         ItemStack returnItem = empty.getDefaultInstance();
         if (!player.isCreative()) {
            Utils.swapItem(player, handIn, returnItem);
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return item == this.asItem() ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   private void removeLayer(BlockState state, BlockPos pos, Level world, Player player) {
      int i = (Integer)state.getValue(PANCAKES);
      if (i == 8) {
         BlockPos up = pos.above();
         BlockState upState = world.getBlockState(up);
         if (upState.getBlock() == state.getBlock()) {
            this.removeLayer(upState, up, world, player);
            return;
         }
      }

      if (i > 1) {
         world.setBlock(pos, (BlockState)state.setValue(PANCAKES, i - 1), 3);
      } else {
         world.removeBlock(pos, false);
      }

      if (state.getValue(TOPPING) != ModBlockProperties.Topping.NONE) {
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160));
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         return (BlockState)blockstate.setValue(PANCAKES, Math.min(8, (Integer)blockstate.getValue(PANCAKES) + 1));
      }

      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag);
   }

   protected boolean isValidGround(BlockState state, BlockGetter level, BlockPos pos) {
      return !state.getCollisionShape(level, pos).getFaceShape(Direction.UP).isEmpty() || state.isFaceSturdy(level, pos, Direction.UP);
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      BlockPos blockpos = pos.below();
      return this.isValidGround(worldIn.getBlockState(blockpos), worldIn, blockpos);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      return !stateIn.canSurvive(worldIn, currentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
      return useContext.getItemInHand().getItem() == this.asItem() && (Integer)state.getValue(PANCAKES) < 8 || super.canBeReplaced(state, useContext);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return SHAPE_BY_LAYER[state.getValue(PANCAKES) - 1];
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{PANCAKES, TOPPING, WATERLOGGED});
   }

   public boolean tryAcceptingFluid(Level world, BlockState state, BlockPos pos, SoftFluidStack fluid) {
      ModBlockProperties.Topping topping = ModBlockProperties.Topping.fromFluid(fluid);
      if (state.getValue(TOPPING) == ModBlockProperties.Topping.NONE && topping != ModBlockProperties.Topping.NONE) {
         world.setBlock(pos, (BlockState)state.setValue(TOPPING, topping), 2);
         world.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
         return true;
      } else {
         return false;
      }
   }

   static {
      Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(2.0, 0.0, 2.0, 14.0, 2.0 + l * 2, 14.0));
   }
}
