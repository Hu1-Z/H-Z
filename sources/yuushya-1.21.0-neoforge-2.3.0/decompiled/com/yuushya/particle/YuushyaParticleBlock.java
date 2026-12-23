package com.yuushya.particle;

import com.yuushya.block.YuushyaBlockFactory;
import com.yuushya.registries.YuushyaRegistryData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class YuushyaParticleBlock extends YuushyaBlockFactory.BlockWithClassType {
   private final YuushyaParticleBlock.ParticleSupplier particleSupplier;

   public YuushyaParticleBlock(
      Properties properties, Integer tipLines, String classType, YuushyaRegistryData.Block.Usage usage, YuushyaParticleBlock.ParticleSupplier particleSupplier
   ) {
      super(properties.noCollission().noOcclusion(), tipLines, classType);
      this.particleSupplier = particleSupplier;
   }

   @Override
   public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
      return Shapes.block();
   }

   public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
      double d = pos.getX();
      double e = pos.getY() + 0.5;
      double f = pos.getZ();
      if (Math.floor(random.nextDouble() * 1000.0) % 2.0 == 1.0) {
         level.addParticle(this.particleSupplier.get(), d + random.nextDouble(), e, f + random.nextDouble(), 0.0, 0.0, 0.0);
      }
   }

   public interface ParticleSupplier {
      SimpleParticleType get();
   }

   public static class YuushyaParticleType extends SimpleParticleType {
      protected YuushyaParticleType(boolean bl) {
         super(bl);
      }

      public static YuushyaParticleBlock.YuushyaParticleType create() {
         return new YuushyaParticleBlock.YuushyaParticleType(true);
      }
   }
}
