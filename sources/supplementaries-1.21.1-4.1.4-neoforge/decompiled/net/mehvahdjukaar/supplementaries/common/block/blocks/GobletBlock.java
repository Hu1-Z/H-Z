package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GobletBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GobletBlock extends WaterBlock implements EntityBlock {
   public static final IntegerProperty LIGHT_LEVEL = ModBlockProperties.LIGHT_LEVEL_0_15;
   protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

   public GobletBlock(Properties properties) {
      super(properties.lightLevel(state -> (Integer)state.getValue(LIGHT_LEVEL)));
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LIGHT_LEVEL, 0)).setValue(WATERLOGGED, false));
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.getBlockEntity(pos) instanceof GobletBlockTile tile && tile.getSoftFluidTank().interactWithPlayer(player, hand, level, pos)) {
         if (!level.isClientSide()) {
            tile.setChanged();
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.getBlockEntity(pos) instanceof GobletBlockTile tile && !player.isShiftKeyDown() && CommonConfigs.Building.GOBLET_DRINK.get()) {
         boolean success = tile.getSoftFluidTank().tryDrinkUpFluid(player, level);
         if (!level.isClientSide()) {
            tile.setChanged();
         }

         if (success && player instanceof ServerPlayer serverPlayer) {
            Utils.awardAdvancement(serverPlayer, Supplementaries.res("nether/goblet"));
         }

         if (success) {
            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIGHT_LEVEL});
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new GobletBlockTile(pPos, pState);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      if (world.getBlockEntity(pos) instanceof GobletBlockTile tile) {
         return tile.fluidHolder.isEmpty() ? 0 : 15;
      } else {
         return 0;
      }
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if (0.05 > random.nextFloat() && world.getBlockEntity(pos) instanceof GobletBlockTile tile) {
         SoftFluidTank tank = tile.getSoftFluidTank();
         if (tank.getFluid().is(MLBuiltinSoftFluids.POTION)) {
            int color = tank.getCachedStillColor(world, pos);
            world.addParticle(
               ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
               pos.getX() + 0.3125 + random.nextFloat() * 0.375,
               pos.getY() + 0.5625,
               pos.getZ() + 0.3125 + random.nextFloat() * 0.375,
               0.0,
               0.0,
               0.0
            );
         }
      }
   }
}
