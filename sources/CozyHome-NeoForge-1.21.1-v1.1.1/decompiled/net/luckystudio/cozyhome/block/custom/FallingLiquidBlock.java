package net.luckystudio.cozyhome.block.custom;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.fountains.FountainSpoutBlock;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FallingLiquidBlock extends Block {
   public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
   public static final BooleanProperty HAS_UNDER = ModProperties.HAS_UNDER;
   public static final VoxelShape BASE = Shapes.or(Block.box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0), new VoxelShape[0]);

   public FallingLiquidBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(CONTAINS, ContainsBlock.NONE)).setValue(HAS_UNDER, false)
      );
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BASE;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{CONTAINS, HAS_UNDER});
   }

   protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
      world.setBlockAndUpdate(
         pos, (BlockState)((BlockState)state.setValue(CONTAINS, this.determineContains(world, pos))).setValue(HAS_UNDER, this.hasUnder(world, pos))
      );
      world.scheduleTick(pos, this, 10);
      super.onPlace(state, world, pos, oldState, notify);
   }

   protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
      world.scheduleTick(pos, this, 10);
      super.neighborChanged(state, world, pos, sourceBlock, sourcePos, notify);
   }

   protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      super.tick(state, world, pos, random);
      if (!canStay(state, world, pos)) {
         world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      } else if (!ModBlockUtilities.isEntityObstructing(world, pos) && ModBlockUtilities.canPlaceBelow(world, pos)) {
         world.setBlockAndUpdate(pos.below(), ModBlocks.FALLING_LIQUID.defaultBlockState());
      }
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      return (BlockState)((BlockState)state.setValue(CONTAINS, this.determineContains((Level)world, pos))).setValue(HAS_UNDER, this.hasUnder(world, pos));
   }

   private static boolean canStay(BlockState state, Level world, BlockPos pos) {
      BlockPos posAbove = pos.above();
      BlockState blockStateAbove = world.getBlockState(posAbove);
      return (blockStateAbove.getBlock() instanceof FountainSpoutBlock || blockStateAbove.getBlock() instanceof FallingLiquidBlock)
         && blockStateAbove.getValue(CONTAINS) == state.getValue(CONTAINS);
   }

   private ContainsBlock determineContains(Level world, BlockPos pos) {
      BlockPos posAbove = pos.above();
      if (world.getBlockState(posAbove).hasProperty(CONTAINS)) {
         ContainsBlock containsAbove = (ContainsBlock)world.getBlockState(posAbove).getValue(CONTAINS);
         if (containsAbove != ContainsBlock.NONE) {
            return containsAbove;
         }
      }

      return ContainsBlock.NONE;
   }

   private boolean hasUnder(LevelAccessor world, BlockPos pos) {
      BlockPos posBelow = pos.below();
      BlockState blockStateBelow = world.getBlockState(posBelow);
      return blockStateBelow.isFaceSturdy(world, pos, Direction.UP);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(HAS_UNDER)) {
         if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            world.addParticle(ParticleTypes.SMOKE, false, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
            return;
         }

         ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
         if (contents == ContainsBlock.WATER) {
            world.addParticle(ParticleTypes.CLOUD, false, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
            world.addParticle(ParticleTypes.SPLASH, false, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
         } else if (contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE) {
            this.spawnTexturedLiquidImpactParticles(world, random, contents, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 2);
         }
      }
   }

   private void spawnTexturedLiquidParticle(
      Level world, ContainsBlock contents, double x, double y, double z, double velocityX, double velocityY, double velocityZ
   ) {
      ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(contents);
      if (!particleStack.isEmpty()) {
         world.addParticle(new ItemParticleOption(ParticleTypes.ITEM, particleStack), false, x, y, z, velocityX, velocityY, velocityZ);
      }
   }

   private void spawnTexturedLiquidImpactParticles(Level world, RandomSource random, ContainsBlock contents, double x, double y, double z, int amount) {
      ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(contents);
      if (!particleStack.isEmpty()) {
         ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, particleStack);

         for (int i = 0; i < amount; i++) {
            double velocityX = (random.nextDouble() - 0.5) * 0.105;
            double velocityY = 0.055 + random.nextDouble() * 0.05;
            double velocityZ = (random.nextDouble() - 0.5) * 0.105;
            world.addParticle(particle, false, x, y, z, velocityX, velocityY, velocityZ);
         }
      }
   }

   protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
      float aboveEntity = (float)entity.getY() + entity.getBbHeight();
      if (!(entity instanceof LivingEntity) || entity.getInBlockState().is(this)) {
         if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            entity.hurt(world.damageSources().lava(), 4.0F);
            entity.igniteForSeconds(3.0F);
            world.addParticle(ParticleTypes.SMOKE, false, pos.getX() + 0.5, aboveEntity, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
         }

         if (state.getValue(CONTAINS) == ContainsBlock.WATER) {
            if (entity.isOnFire()) {
               entity.extinguishFire();
            }

            world.addParticle(ParticleTypes.SPLASH, false, pos.getX() + 0.5, aboveEntity, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
         }

         if (state.getValue(CONTAINS) == ContainsBlock.HONEY || state.getValue(CONTAINS) == ContainsBlock.CHOCOLATE) {
            entity.makeStuckInBlock(state, new Vec3(0.4F, 0.75, 0.4F));
            this.spawnTexturedLiquidParticle(world, (ContainsBlock)state.getValue(CONTAINS), pos.getX() + 0.5, aboveEntity, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
         }
      }

      super.entityInside(state, world, pos, entity);
   }
}
