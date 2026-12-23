package net.luckystudio.cozyhome.block.custom.fountains;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.util.ModSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FountainSpoutBlock extends FaceAttachedHorizontalDirectionalBlock {
   public static final MapCodec<FountainSpoutBlock> CODEC = simpleCodec(FountainSpoutBlock::new);
   public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
   public static final BooleanProperty HAS_UNDER = ModProperties.HAS_UNDER;
   protected static final VoxelShape NORTH_WALL_SHAPE = Block.box(5.0, 10.0, 10.0, 11.0, 16.0, 16.0);
   protected static final VoxelShape SOUTH_WALL_SHAPE = Block.box(5.0, 10.0, 0.0, 11.0, 16.0, 6.0);
   protected static final VoxelShape WEST_WALL_SHAPE = Block.box(10.0, 10.0, 5.0, 16.0, 16.0, 11.0);
   protected static final VoxelShape EAST_WALL_SHAPE = Block.box(0.0, 10.0, 5.0, 6.0, 16.0, 11.0);
   protected static final VoxelShape FLOOR_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
   protected static final VoxelShape CEILING_SHAPE = Block.box(5.0, 10.0, 5.0, 11.0, 16.0, 11.0);

   public FountainSpoutBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HAS_UNDER, false))
                  .setValue(FACING, Direction.NORTH))
               .setValue(CONTAINS, ContainsBlock.NONE))
            .setValue(FACE, AttachFace.WALL)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{CONTAINS, FACE, FACING, HAS_UNDER});
      super.createBlockStateDefinition(builder);
   }

   protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((AttachFace)state.getValue(FACE)) {
         case WALL -> {
            switch ((Direction)state.getValue(FACING)) {
               case EAST:
                  yield EAST_WALL_SHAPE;
               case WEST:
                  yield WEST_WALL_SHAPE;
               case SOUTH:
                  yield SOUTH_WALL_SHAPE;
               default:
                  yield NORTH_WALL_SHAPE;
            }
         }
         case CEILING -> CEILING_SHAPE;
         default -> FLOOR_SHAPE;
      };
   }

   protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
      super.onPlace(state, world, pos, oldState, notify);
      world.setBlockAndUpdate(
         pos,
         (BlockState)((BlockState)state.setValue(CONTAINS, this.determineContains(state, world, pos))).setValue(HAS_UNDER, this.hasUnder(state, world, pos))
      );
      world.scheduleTick(pos, this, 10);
   }

   protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return canStay(world, pos, getConnectedDirection(state).getOpposite());
   }

   public static boolean canStay(LevelReader world, BlockPos pos, Direction direction) {
      BlockPos blockPos = pos.relative(direction);
      return world.getBlockState(blockPos).getBlock() == Blocks.WATER_CAULDRON
         || world.getBlockState(blockPos).getBlock() == Blocks.LAVA_CAULDRON
         || world.getBlockState(blockPos).getBlock() == Blocks.CAULDRON
         || world.getBlockState(blockPos).isFaceSturdy(world, blockPos, direction.getOpposite())
         || world.getBlockState(blockPos).getBlock() instanceof FountainBlock;
   }

   private void elongate(Level world, BlockPos pos) {
      if (world.getBlockState(pos.below()).getBlock() == Blocks.AIR) {
         world.setBlockAndUpdate(pos.below(), ModBlocks.FALLING_LIQUID.defaultBlockState());
      }
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      world.scheduleTick(pos, this, 20);
      return getConnectedDirection(state).getOpposite() == direction && !state.canSurvive(world, pos)
         ? Blocks.AIR.defaultBlockState()
         : (BlockState)((BlockState)state.setValue(CONTAINS, this.determineContains(state, world, pos))).setValue(HAS_UNDER, this.hasUnder(state, world, pos));
   }

   private ContainsBlock determineContains(BlockState state, LevelAccessor world, BlockPos pos) {
      BlockPos targetPos = pos.relative(getConnectedDirection(state).getOpposite());
      BlockState targetState = world.getBlockState(targetPos);
      BooleanProperty property = BlockStateProperties.WATERLOGGED;
      if (this.isFountainBlock(targetState)) {
         ContainsBlock targetContents = (ContainsBlock)targetState.getValue(CONTAINS);
         if (targetContents != ContainsBlock.NONE) {
            return targetContents;
         }
      } else if (targetState.hasProperty(property)) {
         if ((Boolean)targetState.getValue(property)) {
            return ContainsBlock.WATER;
         }
      } else {
         if (targetState.getBlock() == Blocks.WATER_CAULDRON) {
            return ContainsBlock.WATER;
         }

         if (targetState.getBlock() == Blocks.LAVA_CAULDRON) {
            return ContainsBlock.LAVA;
         }
      }

      return ModLiquidCompat.getCreateLiquidFromSource(targetState);
   }

   private boolean isFountainBlock(BlockState targetState) {
      return targetState.getBlock() instanceof FountainBlock;
   }

   private boolean hasUnder(BlockState state, LevelAccessor world, BlockPos pos) {
      BlockPos posBelow = pos.below();
      BlockState blockStateBelow = world.getBlockState(posBelow);
      return state.getValue(FACE) != AttachFace.FLOOR
         && (blockStateBelow.isFaceSturdy(world, pos, Direction.UP) || blockStateBelow.getBlock() instanceof FountainBlock);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
      boolean isFloor = state.getValue(FACE) == AttachFace.FLOOR;
      boolean hasUnder = (Boolean)state.getValue(HAS_UNDER);
      double x = pos.getX() + 0.5;
      double topY = pos.getY() + 0.475;
      double landingY = pos.getY() + 0.1;
      double z = pos.getZ() + 0.5;
      if (isFloor) {
         switch (contents) {
            case LAVA:
            default:
               break;
            case WATER:
               world.addParticle(ParticleTypes.CLOUD, false, x, topY, z, 0.0, 0.1, 0.0);
               this.spawnWaterSplash(world, random, x, topY, z, 4, 0.28);
               break;
            case HONEY:
            case CHOCOLATE:
               world.playSound(null, pos, ModSoundEvents.LIGHT_WATER_FLOW, SoundSource.AMBIENT, 0.05F, 0.75F);
               this.spawnSmallLiquidSpray(world, random, contents, x, topY, z, 4, 0.36, 0.01);
         }
      } else if (hasUnder) {
         switch (contents) {
            case LAVA:
               world.addParticle(ParticleTypes.SMOKE, false, x, landingY, z, 0.0, 0.0, 0.0);
               break;
            case WATER:
               world.playSound(null, pos, ModSoundEvents.LIGHT_WATER_FLOW, SoundSource.AMBIENT, 0.1F, 1.0F);
               world.addParticle(ParticleTypes.CLOUD, false, x, landingY, z, 0.0, 0.0, 0.0);
               this.spawnWaterSplash(world, random, x, landingY, z, 1, 0.0);
               break;
            case HONEY:
            case CHOCOLATE:
               world.playSound(null, pos, ModSoundEvents.LIGHT_WATER_FLOW, SoundSource.AMBIENT, 0.05F, 0.75F);
               this.spawnSmallLiquidSpray(world, random, contents, x, landingY, z, 2, 0.055, 0.105);
         }
      }
   }

   private void spawnWaterSplash(Level world, RandomSource random, double x, double y, double z, int amount, double upwardVelocity) {
      for (int i = 0; i < amount; i++) {
         double velocityX = (random.nextDouble() - 0.5) * 0.045;
         double velocityY = upwardVelocity + random.nextDouble() * 0.1;
         double velocityZ = (random.nextDouble() - 0.5) * 0.045;
         world.addParticle(ParticleTypes.SPLASH, false, x, y, z, velocityX, velocityY, velocityZ);
      }
   }

   private void spawnSmallLiquidSpray(
      Level world, RandomSource random, ContainsBlock contents, double x, double y, double z, int amount, double upwardVelocity, double horizontalSpread
   ) {
      ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(contents);
      if (!particleStack.isEmpty()) {
         ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, particleStack);

         for (int i = 0; i < amount; i++) {
            double velocityX = (random.nextDouble() - 0.5) * horizontalSpread;
            double velocityY = upwardVelocity + random.nextDouble() * 0.08;
            double velocityZ = (random.nextDouble() - 0.5) * horizontalSpread;
            world.addParticle(particle, false, x, y, z, velocityX, velocityY, velocityZ);
         }
      }
   }

   protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      BlockPos posBehind = pos.relative(getConnectedDirection(state).getOpposite());
      BlockState stateBehind = world.getBlockState(posBehind);
      BlockPos posBelow = pos.below();
      BlockState stateBelow = world.getBlockState(posBelow);
      ContainsBlock contains = (ContainsBlock)state.getValue(CONTAINS);
      this.spawnScheduledSpoutParticles(world, state, pos, random, contains);
      if (contains != ContainsBlock.NONE && this.canPullLiquid(stateBehind) && this.canPourLiquidBelow(stateBelow, contains)) {
         if (stateBelow.getBlock() instanceof FountainBlock) {
            world.setBlock(posBelow, (BlockState)stateBelow.setValue(CONTAINS, contains), 3);
         } else if (stateBelow.is(Blocks.CAULDRON) && ModLiquidCompat.canUseVanillaCauldron(contains)) {
            BlockState filledCauldron = contains == ContainsBlock.WATER
               ? (BlockState)Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3)
               : Blocks.LAVA_CAULDRON.defaultBlockState();
            world.setBlock(posBelow, filledCauldron, 3);
         }

         if (stateBehind.getBlock() instanceof FountainBlock) {
            world.setBlock(posBehind, (BlockState)stateBehind.setValue(CONTAINS, ContainsBlock.NONE), 3);
         } else if (!stateBehind.is(Blocks.WATER_CAULDRON) && !stateBehind.is(Blocks.LAVA_CAULDRON)) {
            if (ModLiquidCompat.getCreateLiquidFromSource(stateBehind) != ContainsBlock.NONE) {
               world.setBlock(posBehind, Blocks.AIR.defaultBlockState(), 3);
            }
         } else {
            world.setBlock(posBehind, Blocks.CAULDRON.defaultBlockState(), 3);
         }
      } else if (!ModBlockUtilities.isEntityObstructing(world, pos) && ModBlockUtilities.canPlaceBelow(world, pos) && contains != ContainsBlock.NONE) {
         this.elongate(world, pos);
      }

      BlockState currentState = world.getBlockState(pos);
      if (currentState.getBlock() == this && currentState.hasProperty(CONTAINS) && currentState.getValue(CONTAINS) != ContainsBlock.NONE) {
         world.scheduleTick(pos, this, 4);
      }
   }

   private void spawnScheduledSpoutParticles(ServerLevel world, BlockState state, BlockPos pos, RandomSource random, ContainsBlock contents) {
      if (contents != ContainsBlock.NONE && state.getValue(FACE) == AttachFace.FLOOR) {
         double x = pos.getX() + 0.5;
         double y = pos.getY() + 0.475;
         double z = pos.getZ() + 0.5;
         switch (contents) {
            case LAVA:
               this.spawnServerLavaSpark(world, random, x, y, z);
               break;
            case WATER:
               this.spawnServerWaterSplash(world, random, x, y, z, 5, 0.3, 0.03);
               break;
            case HONEY:
            case CHOCOLATE:
               this.spawnServerSmallLiquidSpray(world, random, contents, x, y, z, 4, 0.34, 0.01);
         }
      }
   }

   private void spawnServerWaterSplash(
      ServerLevel world, RandomSource random, double x, double y, double z, int amount, double upwardVelocity, double horizontalSpread
   ) {
      for (int i = 0; i < amount; i++) {
         double velocityX = (random.nextDouble() - 0.5) * horizontalSpread;
         double velocityY = upwardVelocity + random.nextDouble() * 0.08;
         double velocityZ = (random.nextDouble() - 0.5) * horizontalSpread;
         world.sendParticles(ParticleTypes.SPLASH, x, y, z, 0, velocityX, velocityY, velocityZ, 1.0);
      }
   }

   private void spawnServerLavaSpark(ServerLevel world, RandomSource random, double x, double y, double z) {
      if (random.nextInt(5) != 0) {
         double velocityX = (random.nextDouble() - 0.5) * 0.01;
         double velocityY = 0.24 + random.nextDouble() * 0.07;
         double velocityZ = (random.nextDouble() - 0.5) * 0.01;
         world.sendParticles(ParticleTypes.LAVA, x, y, z, 0, velocityX, velocityY, velocityZ, 1.0);
      }
   }

   private void spawnServerSmallLiquidSpray(
      ServerLevel world, RandomSource random, ContainsBlock contents, double x, double y, double z, int amount, double upwardVelocity, double horizontalSpread
   ) {
      ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(contents);
      if (!particleStack.isEmpty()) {
         ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, particleStack);

         for (int i = 0; i < amount; i++) {
            double velocityX = (random.nextDouble() - 0.5) * horizontalSpread;
            double velocityY = upwardVelocity + random.nextDouble() * 0.08;
            double velocityZ = (random.nextDouble() - 0.5) * horizontalSpread;
            world.sendParticles(particle, x, y, z, 0, velocityX, velocityY, velocityZ, 1.0);
         }
      }
   }

   private boolean canPullLiquid(BlockState state) {
      Block block = state.getBlock();
      return block instanceof FountainBlock
         || block == Blocks.WATER_CAULDRON && (Integer)state.getValue(BlockStateProperties.LEVEL_CAULDRON) == 3
         || block == Blocks.LAVA_CAULDRON
         || ModLiquidCompat.getCreateLiquidFromSource(state) != ContainsBlock.NONE;
   }

   private boolean canPourLiquidBelow(BlockState state, ContainsBlock contents) {
      Block block = state.getBlock();
      return block instanceof FountainBlock && state.getValue(CONTAINS) == ContainsBlock.NONE
         || block == Blocks.CAULDRON && ModLiquidCompat.canUseVanillaCauldron(contents);
   }

   protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
      if (!(entity instanceof LivingEntity) || entity.getInBlockState().is(this)) {
         if (state.getValue(CONTAINS) == ContainsBlock.WATER && entity.isOnFire()) {
            entity.extinguishFire();
         }

         if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            entity.hurt(world.damageSources().lava(), 4.0F);
            entity.igniteForSeconds(3.0F);
         }
      }

      super.entityInside(state, world, pos, entity);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag options) {
      super.appendHoverText(stack, context, tooltip, options);
      tooltip.add(Component.translatable("tooltip.cozyhome.pours_liquid_from_liquid_holding_blocks_into_others").withStyle(ChatFormatting.GRAY));
   }
}
