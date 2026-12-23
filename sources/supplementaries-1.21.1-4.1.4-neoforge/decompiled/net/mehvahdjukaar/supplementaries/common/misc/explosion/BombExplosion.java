package net.mehvahdjukaar.supplementaries.common.misc.explosion;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.TntBehavior;
import net.mehvahdjukaar.supplementaries.common.entities.BombEntity;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.reg.ModDamageSources;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BombExplosion {
   public static final int RADIUS_PACKET_SCALE = 10;
   private static final float DEFAULT_EXPLOSION_VOLUME = 4.0F;

   public static Explosion createExplosion(Entity source, ServerLevel level, double x, double y, double z, BombEntity.BombType type, boolean breaksBlocks) {
      ExplosionInteraction interaction = breaksBlocks ? ExplosionInteraction.BLOCK : ExplosionInteraction.TRIGGER;
      DamageSource damageSource = getBombDamageSource(source);
      ExplosionDamageCalculator damageCalculator = new BombExplosion.BombExplosionDamageCalculator(type);
      double radius = type.getRadius();
      NetworkHelper.sendToAllClientPlayersTrackingEntity(
         source, new ClientBoundParticlePacket(new Vec3(x, y, z), ClientBoundParticlePacket.Kind.BOMB_EXPLOSION, Mth.ceil(radius * 10.0))
      );
      boolean ownSound = type.explosionVolume() < 4.0F;
      Explosion explosion = level.explode(
         source,
         damageSource,
         damageCalculator,
         x,
         y,
         z,
         (float)radius,
         false,
         interaction,
         (ParticleOptions)ModParticles.BOMB_EXPLOSION_PARTICLE.get(),
         (ParticleOptions)ModParticles.BOMB_EXPLOSION_PARTICLE.get(),
         (Holder)(ownSound ? Holder.direct(SoundEvents.EMPTY) : ModSounds.BOMB_EXPLOSION)
      );
      if (ownSound) {
         level.playSound(
            null, x, y, z, (SoundEvent)ModSounds.BOMB_EXPLOSION.get(), SoundSource.BLOCKS, type.explosionVolume(), type.explosionPitch(level.getRandom())
         );
      }

      return explosion;
   }

   @NotNull
   private static DamageSource getBombDamageSource(Entity source) {
      return ModDamageSources.bombExplosion(source.level(), source, Explosion.getIndirectSourceEntityInternal(source));
   }

   private static class BombExplosionDamageCalculator extends ExplosionDamageCalculator {
      private final BombEntity.BombType type;

      public BombExplosionDamageCalculator(BombEntity.BombType type) {
         this.type = type;
      }

      public boolean shouldBlockExplode(Explosion explosion, BlockGetter reader, BlockPos pos, BlockState state, float power) {
         return switch (this.type.breakMode()) {
            case ALL -> true;
            case WEAK -> state.canBeReplaced(Fluids.WATER) || state.is(ModTags.BOMB_BREAKABLE) || TntBehavior.explodesWhenExploded(state);
            default -> false;
         };
      }
   }
}
