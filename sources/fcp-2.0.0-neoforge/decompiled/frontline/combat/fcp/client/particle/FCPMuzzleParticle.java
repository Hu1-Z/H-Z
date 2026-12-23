package frontline.combat.fcp.client.particle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class FCPMuzzleParticle extends TextureSheetParticle {
   private static final float SIZE_UNIT = 0.2F;
   private final SpriteSet sprites;
   private final float fade;
   private final int animationSpeed;
   private final int frameCount;
   private final int layer;
   private final float startSize;
   private final float endSize;
   private final float targetR;
   private final float targetG;
   private final float targetB;
   private final boolean lingerSmoke;
   private final int movementDuration;
   private final double initialXd;
   private final double initialYd;
   private final double initialZd;
   private final int attachVehicleId;
   private final int attachSeatIndex;
   private double lastMuzzleX = Double.NaN;
   private double lastMuzzleY = Double.NaN;
   private double lastMuzzleZ = Double.NaN;

   protected FCPMuzzleParticle(
      ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, FCPMuzzleParticleOption options
   ) {
      super(level, x, y, z);
      this.sprites = sprites;
      this.fade = options.fade();
      this.animationSpeed = Math.max(1, options.animationSpeed());
      this.frameCount = Math.max(1, options.frameCount());
      this.layer = options.layer();
      this.lingerSmoke = options.lingerSmoke();
      this.movementDuration = options.movementDuration();
      this.targetR = options.red();
      this.targetG = options.green();
      this.targetB = options.blue();
      this.startSize = 0.2F * options.baseScale();
      this.endSize = 0.2F * options.targetScale();
      this.initialXd = vx;
      this.initialYd = vy;
      this.initialZd = vz;
      this.attachVehicleId = options.attachVehicleId();
      this.attachSeatIndex = options.attachSeatIndex();
      this.quadSize = this.startSize;
      this.lifetime = Math.max(1, options.life());
      this.hasPhysics = false;
      this.xd = vx;
      this.yd = vy;
      this.zd = vz;
      this.roll = this.layer == 0 ? (float)(this.random.nextDouble() * Math.PI * 2.0) : 0.0F;
      switch (this.layer) {
         case 0:
            this.gravity = 0.0F;
            this.rCol = this.targetR;
            this.gCol = this.targetG;
            this.bCol = this.targetB;
            this.alpha = this.lingerSmoke ? 0.24F : 0.18F;
            this.setSprite(sprites.get(this.random.nextInt(this.frameCount), this.frameCount));
            break;
         case 1:
            this.gravity = 0.0F;
            this.rCol = 1.0F;
            this.gCol = 1.0F;
            this.bCol = 1.0F;
            this.alpha = 1.0F;
            this.setSprite(sprites.get(this.random.nextInt(this.frameCount), this.frameCount));
            break;
         case 2:
            this.gravity = 0.0F;
            this.rCol = 1.0F;
            this.gCol = 0.95F;
            this.bCol = 0.8F;
            this.alpha = 1.0F;
            this.setSprite(sprites.get(this.random.nextInt(this.frameCount), this.frameCount));
            break;
         case 3:
            this.gravity = 0.0F;
            this.rCol = this.targetR;
            this.gCol = this.targetG;
            this.bCol = this.targetB;
            this.alpha = 0.95F;
            this.setSprite(sprites.get(0, 1));
            break;
         default:
            this.gravity = 0.0F;
            this.alpha = 1.0F;
            this.setSprite(sprites.get(0, 1));
      }

      this.setSize(this.quadSize, this.quadSize);
   }

   protected int getLightColor(float partialTick) {
      return this.layer == 0 ? super.getLightColor(partialTick) : 15728880;
   }

   public ParticleRenderType getRenderType() {
      return FCPParticleRenderTypes.noDepthWrite();
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.applyBarrelMovement();
         if (this.layer == 0) {
            if (this.lingerSmoke) {
               this.xd *= 0.9;
               this.yd = this.yd * 0.9 + 0.004;
               this.zd *= 0.9;
            } else if (this.movementDuration > 0 && this.age <= this.movementDuration) {
               float factor = (float)(this.movementDuration - this.age) / this.movementDuration;
               this.clampVelocityToInitial(factor);
            }
         } else if (this.movementDuration > 0 && this.age <= this.movementDuration) {
            float factor = (float)(this.movementDuration - this.age) / this.movementDuration;
            this.clampVelocityToInitial(factor);
         } else if (this.layer == 2) {
            this.xd *= 0.96;
            this.yd *= 0.96;
            this.zd *= 0.96;
         }

         this.move(this.xd, this.yd, this.zd);
         float progress = (float)this.age / this.lifetime;
         this.quadSize = Mth.lerp(progress, this.startSize, this.endSize);
         this.setSize(this.quadSize, this.quadSize);
         if (this.frameCount > 1 && this.layer == 0) {
            int frame = (this.age / this.animationSpeed % this.frameCount + this.frameCount) % this.frameCount;
            this.setSprite(this.sprites.get(frame, this.frameCount));
         }

         if (this.layer == 3 || this.layer == 1 || this.layer == 2) {
            this.alpha = this.alpha * this.fade;
         } else if (this.layer == 0) {
            if (this.age < 2) {
               this.alpha = this.alpha * (this.age / 2.0F);
            }

            float fadeStart = this.lingerSmoke ? 0.45F : 0.25F;
            if (progress > fadeStart) {
               float tail = (progress - fadeStart) / (1.0F - fadeStart);
               this.alpha = this.alpha * (1.0F - tail * (this.lingerSmoke ? 0.04F : 0.025F));
            }

            this.alpha = this.alpha * this.fade;
         }
      }
   }

   private void applyBarrelMovement() {
      if (this.attachVehicleId >= 0 && this.layer == 0) {
         if (this.level.getEntity(this.attachVehicleId) instanceof VehicleEntity vehicle) {
            double[] last = new double[]{this.lastMuzzleX, this.lastMuzzleY, this.lastMuzzleZ};
            double[] pos = new double[]{this.x, this.y, this.z};
            BarrelMuzzleTracking.applyFollowDelta(vehicle, this.attachSeatIndex, last, pos, 0.4F);
            this.x = pos[0];
            this.y = pos[1];
            this.z = pos[2];
            this.lastMuzzleX = last[0];
            this.lastMuzzleY = last[1];
            this.lastMuzzleZ = last[2];
         }
      }
   }

   private void clampVelocityToInitial(float factor) {
      double maxX = Math.abs(this.initialXd * factor);
      double maxY = Math.abs(this.initialYd * factor);
      double maxZ = Math.abs(this.initialZd * factor);
      if (Math.abs(this.xd) > maxX) {
         this.xd = Math.signum(this.xd) * maxX;
      }

      if (Math.abs(this.yd) > maxY) {
         this.yd = Math.signum(this.yd) * maxY;
      }

      if (Math.abs(this.zd) > maxZ) {
         this.zd = Math.signum(this.zd) * maxZ;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<FCPMuzzleParticleOption> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(FCPMuzzleParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new FCPMuzzleParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, type);
      }
   }
}
