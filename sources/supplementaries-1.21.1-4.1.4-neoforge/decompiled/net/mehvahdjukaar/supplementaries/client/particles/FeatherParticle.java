package net.mehvahdjukaar.supplementaries.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class FeatherParticle extends TextureSheetParticle {
   private static final float[] SPRITE_TILTS = new float[]{43.0F, 0.0F, -16.0F};
   private static final int GROUND_LIFETIME = 20;
   private static final int FADE_TICKS = 10;
   private static final double FLUTTER_DAMPING = 20.0;
   private final float rotSpeed;
   private final int spinPhaseOffset;
   private boolean fluttering = false;
   private int flutterStartAge;
   private float rotOffset = 0.0F;
   private int groundTime = 0;

   private FeatherParticle(ClientLevel worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double speedX, double speedY, double speedZ) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.quadSize = this.quadSize * (float)(1.3125 + this.random.nextFloat() * 0.15);
      this.lifetime = 360 + this.random.nextInt(60);
      this.rotSpeed = Mth.clamp(2.0F * (0.045F + this.random.nextFloat() * 0.08F) + ((float)speedY - 0.03F), 0.02F, 0.5F);
      this.spinPhaseOffset = (int)(this.random.nextFloat() * (float) (Math.PI * 2) / this.rotSpeed);
      this.xd = speedX + (this.random.nextFloat() * 2.0 - 1.0) * 0.008F;
      this.yd = speedY;
      this.zd = speedZ + (this.random.nextFloat() * 2.0 - 1.0) * 0.008F;
      this.gravity = 0.007F;
   }

   private void setRotOffset(int spriteIndex) {
      this.rotOffset = SPRITE_TILTS[spriteIndex % SPRITE_TILTS.length] * (float) (Math.PI / 180.0);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age < this.lifetime && this.groundTime <= 20) {
         this.yd = this.yd - 0.04 * this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd = this.xd * this.friction;
         this.yd = this.yd * this.friction;
         this.zd = this.zd * this.friction;
         if (!this.onGround) {
            if (!this.fluttering) {
               float rot = (float)((this.age + this.spinPhaseOffset) * this.rotSpeed % (Math.PI * 2));
               if (this.yd <= 0.0 && rot > 0.0F && rot < 0.01 + this.rotSpeed * 2.0F) {
                  this.fluttering = true;
                  this.flutterStartAge = this.age;
               }

               this.oRoll = this.roll;
               this.roll = rot;
            } else {
               int t = this.age - this.flutterStartAge;
               double swingFreq = 1.0F - this.rotSpeed;
               float minAmplitude = (float)(swingFreq / 2.0);
               float amplitude = (float)((swingFreq - minAmplitude) * Math.exp(-t / 20.0)) + minAmplitude;
               float angularSpeed = (float)(this.rotSpeed / swingFreq);
               this.oRoll = this.roll;
               this.roll = Mth.sin(t * angularSpeed) * amplitude;
            }
         } else {
            this.groundTime++;
            this.oRoll = this.roll;
            this.yd = 0.0;
         }

         int ticksLeft = Math.min(this.lifetime - this.age, 20 - this.groundTime);
         this.alpha = ticksLeft >= 10 ? 1.0F : Math.max(0.0F, ticksLeft / 10.0F);
      } else {
         this.remove();
      }
   }

   public void render(VertexConsumer builder, Camera camera, float partialTicks) {
      Quaternionf quaternion;
      if (this.roll == 0.0F && this.rotOffset == 0.0F) {
         quaternion = camera.rotation();
      } else {
         quaternion = new Quaternionf(camera.rotation());
         float p = 180.0F / (float)Math.PI;
         float f3 = Mth.rotLerp(partialTicks, (this.rotOffset + this.oRoll) * p, (this.rotOffset + this.roll) * p);
         quaternion.mul(Axis.ZP.rotation(f3 / p));
      }

      this.renderRotatedQuad(builder, camera, quaternion, partialTicks);
   }

   protected void renderRotatedQuad(VertexConsumer vertexConsumer, Camera camera, Quaternionf quaternionf, float f) {
      Vec3 vec3 = camera.getPosition();
      float lift = this.getQuadSize(f);
      float g = (float)(Mth.lerp(f, this.xo, this.x) - vec3.x());
      float h = (float)(Mth.lerp(f, this.yo, this.y) - vec3.y()) + lift;
      float i = (float)(Mth.lerp(f, this.zo, this.z) - vec3.z());
      this.renderRotatedQuad(vertexConsumer, quaternionf, g, h, i, f);
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public Factory(SpriteSet sprite) {
         this.spriteSet = sprite;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         FeatherParticle particle = new FeatherParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed);
         int i = particle.random.nextInt(FeatherParticle.SPRITE_TILTS.length);
         particle.setRotOffset(i);
         particle.setSprite(this.spriteSet.get(i, FeatherParticle.SPRITE_TILTS.length - 1));
         return particle;
      }
   }
}
