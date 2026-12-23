package frontline.combat.fcp.compat.vpb;

import com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType;
import javax.annotation.Nullable;

public final class WarheadStats {
   public final float directDamage;
   public final float explosionDamage;
   public final float explosionRadius;
   @Nullable
   public final ParticleType explosionParticle;
   public final int fireTime;
   public final boolean destroyBlocks;
   @Nullable
   public final String type;
   public final float penetration;
   public final float blockDamage;

   public WarheadStats(
      float directDamage,
      float explosionDamage,
      float explosionRadius,
      @Nullable ParticleType explosionParticle,
      int fireTime,
      boolean destroyBlocks,
      @Nullable String type,
      float penetration,
      float blockDamage
   ) {
      this.directDamage = directDamage;
      this.explosionDamage = explosionDamage;
      this.explosionRadius = explosionRadius;
      this.explosionParticle = explosionParticle;
      this.fireTime = fireTime;
      this.destroyBlocks = destroyBlocks;
      this.type = type;
      this.penetration = penetration;
      this.blockDamage = blockDamage;
   }

   public boolean hasExplosion() {
      return this.explosionDamage > 0.0F && this.explosionRadius > 0.0F;
   }

   public boolean hasDirectHit() {
      return this.directDamage > 0.0F;
   }

   public ParticleType resolveExplosionParticle() {
      return this.explosionParticle != null ? this.explosionParticle : particleTypeForRadius(this.explosionRadius);
   }

   public static ParticleType particleTypeForRadius(float radius) {
      if (radius < 2.0F) {
         return ParticleType.MINI;
      } else if (radius < 4.0F) {
         return ParticleType.SMALL;
      } else if (radius < 7.0F) {
         return ParticleType.MEDIUM;
      } else if (radius < 10.0F) {
         return ParticleType.LARGE;
      } else {
         return radius < 20.0F ? ParticleType.HUGE : ParticleType.GIANT;
      }
   }

   @Override
   public String toString() {
      return "WarheadStats{direct="
         + this.directDamage
         + ", explosion="
         + this.explosionDamage
         + ", radius="
         + this.explosionRadius
         + ", particle="
         + (this.explosionParticle != null ? this.explosionParticle : "auto")
         + ", fireTime="
         + this.fireTime
         + ", destroyBlocks="
         + this.destroyBlocks
         + ", type="
         + this.type
         + ", pen="
         + this.penetration
         + ", blockDamage="
         + this.blockDamage
         + "}";
   }
}
