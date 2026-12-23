package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

public class RotationTrailParticle extends SimpleAnimatedParticle {
   public static final float SPEED = 11.0F;
   public static final int LIFE = 8;
   private static final float AL = 0.6F;
   private final Vec3 axis;
   private final Vec3 origin;
   private final double radius;
   private float angularVelocity;
   private float currentAngle;
   private float fadeR;
   private float fadeG;
   private float fadeB;

   private RotationTrailParticle(
      ClientLevel clientWorld, double x, double y, double z, Vec3 center, Vec3 rotationAxis, int ccw, double radius, double angle, SpriteSet sprite
   ) {
      super(clientWorld, x, y, z, sprite, -5.0E-4F);
      this.origin = center;
      this.axis = rotationAxis;
      this.angularVelocity = ccw * 11.0F * (float) (Math.PI / 180.0);
      this.radius = radius;
      this.currentAngle = (float)angle;
      this.xd = 0.0;
      this.yd = 0.0;
      this.zd = 0.0;
      this.setSize(0.01F, 0.01F);
      this.quadSize *= 0.625F;
      this.lifetime = 8;
      this.setColor(ClientConfigs.Particles.TURN_INITIAL_COLOR.get());
      this.setFadeColor(ClientConfigs.Particles.TURN_FADE_COLOR.get());
      this.setSpriteFromAge(sprite);
      this.alpha = 0.6F;
      this.hasPhysics = false;
   }

   public static float increment(float age, int step) {
      return 11.0F * step * (1.0F - (step + 2.0F * (age - 1.0F)) / 16.0F);
   }

   public void tick() {
      super.tick();
      this.setAlpha(0.6F - (float)this.age / this.lifetime * 0.6F * 0.7F);
   }

   public void setFadeColor(int pRgb) {
      this.fadeR = ((pRgb & 0xFF0000) >> 16) / 255.0F;
      this.fadeG = ((pRgb & 0xFF00) >> 8) / 255.0F;
      this.fadeB = (pRgb & 0xFF) / 255.0F;
      super.setFadeColor(pRgb);
   }

   public void move(double x, double y, double z) {
      this.rCol = this.rCol + (this.fadeR - this.rCol) * 0.1F;
      this.gCol = this.gCol + (this.fadeG - this.gCol) * 0.1F;
      this.bCol = this.bCol + (this.fadeB - this.bCol) * 0.1F;
      this.currentAngle = this.currentAngle + this.angularVelocity;
      Vec3 rot = new Vec3(this.radius, 0.0, 0.0).yRot(this.currentAngle);
      Vec3 newPos = MthUtils.changeBasisN(this.axis, rot).add(this.origin);
      this.angularVelocity *= 0.75F;
      super.move(newPos.x - this.x, newPos.y - this.y, newPos.z - this.z);
   }

   public int getLightColor(float pPartialTick) {
      BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
      return this.level.hasChunkAt(blockpos) ? LevelRenderer.getLightColor(this.level, blockpos) : 0;
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(
         SimpleParticleType type, ClientLevel world, double centerX, double centerY, double centerZ, double direction, double radius, double initialAngle
      ) {
         Vec3 center = new Vec3(centerX, centerY, centerZ);
         int ccw = 1;
         if (direction < 0.0) {
            ccw = -1;
            direction = -direction;
         }

         Direction dir = Direction.from3DDataValue((int)direction);
         float radAngle = (float)(initialAngle * (float) (Math.PI / 180.0));
         Vec3 axis = MthUtils.V3itoV3(dir.getNormal());
         Vec3 rot = new Vec3(radius, 0.0, 0.0).yRot(radAngle);
         Vec3 newPos = MthUtils.changeBasisN(axis, rot).add(center);
         return new RotationTrailParticle(world, newPos.x, newPos.y, newPos.z, center, axis, ccw, radius, radAngle, this.sprites);
      }
   }
}
